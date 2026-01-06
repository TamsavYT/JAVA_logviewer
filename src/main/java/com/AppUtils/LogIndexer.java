package com.AppUtils;

import com.Logger.Logger;
import com.LuceneUtils.LuceneIndexer;
import com.Parsers.EventLogParser;
import com.Parsers.ParsedLog;
import com.Parsers.SyslogParser;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LogIndexer {

    public static void indexLog(String logFile, String type) throws Exception {
        String indexDir = "/tmp/log/lucene-index/" + (type.equalsIgnoreCase("eventlog") ? "eventlog" : "syslog");
        LuceneIndexer indexer = new LuceneIndexer(indexDir);

        try (BufferedReader br = new BufferedReader(new FileReader(logFile))) {
            if ("eventlog".equalsIgnoreCase(type)) {
                StringBuilder xmlBuffer = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("---")) {
                        if (xmlBuffer.length() > 0) {
                            processEventLog(xmlBuffer.toString(), indexer);
                            xmlBuffer.setLength(0);
                        }
                        continue;
                    }
                    xmlBuffer.append(line).append("\n");
                    if (trimmed.endsWith("</Event>")) {
                        processEventLog(xmlBuffer.toString(), indexer);
                        xmlBuffer.setLength(0);
                    }
                }
                if (xmlBuffer.length() > 0) {
                    processEventLog(xmlBuffer.toString(), indexer);
                }
            } else {
                String line;
                while ((line = br.readLine()) != null) {
                    ParsedLog log = SyslogParser.parse(line);
                    if (log != null) {
                        indexer.indexLog(log, line);
                    }
                }
            }
        } catch (IOException e) {
            Logger.log(e);
        }
        indexer.commit();
        indexer.close();
    }

    private static void processEventLog(String xml, LuceneIndexer indexer) throws IOException {
        ParsedLog log = EventLogParser.parse(xml);
        if (log != null) {
            indexer.indexLog(log, xml);
        }
    }
}
