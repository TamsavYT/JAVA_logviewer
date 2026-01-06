package com.Processor;

import com.Logger.Logger;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogSplitter {

    private static final Pattern SYSLOG_TIMESTAMP_PATTERN = Pattern.compile("<\\d+>([^ ]+)");
    private static final Pattern EVENTLOG_TIMESTAMP_PATTERN = Pattern.compile("SystemTime=\"([^\"]+)\"");

    public List<SplitFile> splitByHourlyTimestamp(File inputFile, String logType) {
        if ("eventlog".equalsIgnoreCase(logType)) {
            return splitEventLog(inputFile);
        } else {
            return splitSyslog(inputFile);
        }
    }

    private List<SplitFile> splitSyslog(File inputFile) {
        Map<String, FileWriter> writerMap = new HashMap<>();
        Map<String, SplitFile> splitFileMap = new HashMap<>();
        List<SplitFile> results = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            int unparseableCount = 0;

            while ((line = br.readLine()) != null) {
                String timestamp = extractSyslogTimestamp(line);
                String timeBucket;

                if (timestamp != null) {
                    timeBucket = getTimeBucket(timestamp);
                } else {
                    timeBucket = "unparseable";
                    unparseableCount++;
                }

                FileWriter writer = writerMap.get(timeBucket);
                if (writer == null) {
                    File splitFile = createSplitFile(inputFile, timeBucket, "syslog");
                    writer = new FileWriter(splitFile, true);
                    writerMap.put(timeBucket, writer);

                    SplitFile sf = new SplitFile(splitFile, timeBucket);
                    splitFileMap.put(timeBucket, sf);
                    results.add(sf);
                }

                writer.write(line + "\n");
                splitFileMap.get(timeBucket).incrementLogCount();
            }

            if (unparseableCount > 0) {
                Logger.log("Syslog splitting: " + unparseableCount + " unparseable lines");
            }

        } catch (IOException e) {
            Logger.log("Error splitting syslog file", e);
        } finally {
            for (FileWriter writer : writerMap.values()) {
                try {
                    writer.close();
                } catch (IOException e) {
                    Logger.log("Error closing writer", e);
                }
            }
        }

        return results;
    }

    private List<SplitFile> splitEventLog(File inputFile) {
        Map<String, FileWriter> writerMap = new HashMap<>();
        Map<String, SplitFile> splitFileMap = new HashMap<>();
        List<SplitFile> results = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile))) {
            String line;
            StringBuilder xmlBuffer = new StringBuilder();

            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.isEmpty() || trimmed.startsWith("---")) {
                    if (xmlBuffer.length() > 0) {
                        processEventLogEntry(xmlBuffer.toString(), writerMap, splitFileMap, results, inputFile);
                        xmlBuffer.setLength(0);
                    }
                    continue;
                }

                xmlBuffer.append(line).append("\n");

                if (trimmed.endsWith("</Event>")) {
                    processEventLogEntry(xmlBuffer.toString(), writerMap, splitFileMap, results, inputFile);
                    xmlBuffer.setLength(0);
                }
            }

            if (xmlBuffer.length() > 0) {
                processEventLogEntry(xmlBuffer.toString(), writerMap, splitFileMap, results, inputFile);
            }

        } catch (IOException e) {
            Logger.log("Error splitting eventlog file", e);
        } finally {
            for (FileWriter writer : writerMap.values()) {
                try {
                    writer.close();
                } catch (IOException e) {
                    Logger.log("Error closing writer", e);
                }
            }
        }

        return results;
    }

    private void processEventLogEntry(String xmlContent, Map<String, FileWriter> writerMap,
            Map<String, SplitFile> splitFileMap, List<SplitFile> results,
            File inputFile) {
        String timestamp = extractEventLogTimestamp(xmlContent);
        String timeBucket;

        if (timestamp != null) {
            timeBucket = getTimeBucket(timestamp);
        } else {
            timeBucket = "unparseable";
        }

        try {
            FileWriter writer = writerMap.get(timeBucket);
            if (writer == null) {
                File splitFile = createSplitFile(inputFile, timeBucket, "eventlog");
                writer = new FileWriter(splitFile, true);
                writerMap.put(timeBucket, writer);

                SplitFile sf = new SplitFile(splitFile, timeBucket);
                splitFileMap.put(timeBucket, sf);
                results.add(sf);
            }

            writer.write(xmlContent);
            if (!xmlContent.endsWith("\n")) {
                writer.write("\n");
            }
            splitFileMap.get(timeBucket).incrementLogCount();

        } catch (IOException e) {
            Logger.log("Error writing eventlog entry", e);
        }
    }

    private String extractSyslogTimestamp(String line) {
        Matcher matcher = SYSLOG_TIMESTAMP_PATTERN.matcher(line);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String extractEventLogTimestamp(String xmlContent) {
        Matcher matcher = EVENTLOG_TIMESTAMP_PATTERN.matcher(xmlContent);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String getTimeBucket(String timestamp) {
        try {
            Instant instant;

            try {
                OffsetDateTime odt = OffsetDateTime.parse(timestamp);
                instant = odt.toInstant();
            } catch (Exception e) {
                instant = Instant.parse(timestamp);
            }

            ZonedDateTime zdt = instant.atZone(ZoneId.of("UTC"));
            return String.format("%04d%02d%02d_%02d%02d%02d",
                    zdt.getYear(),
                    zdt.getMonthValue(),
                    zdt.getDayOfMonth(),
                    zdt.getHour(),
                    zdt.getMinute(),
                    0);

        } catch (Exception e) {
            Logger.log("Failed to parse timestamp: " + timestamp, e);
            return "unparseable";
        }
    }

    private File createSplitFile(File originalFile, String timeBucket, String logType) {
        File parentDir = originalFile.getParentFile();
        String fileName;

        if ("unparseable".equals(timeBucket)) {
            fileName = logType + "_unparseable_" + System.currentTimeMillis() + ".log";
        } else {
            fileName = logType + "_" + timeBucket + ".log";
        }

        return new File(parentDir, fileName);
    }
}
