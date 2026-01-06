package com.Parsers;

import com.Logger.Logger;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SyslogParser {

    private static final Pattern LOG_PATTERN = Pattern.compile(
            "<\\d+>(?<timestamp>[^ ]+) (?<host>[^ ]+) (?<program>[^ ]+) (?<message>.*)");
    private static final Pattern KV_PATTERN = Pattern.compile("(\\w+)=((?:\"[^\"]*\")|(?:'[^']*')|[^\\s\"]+)");

    public static ParsedLog parse(String line) {
        Matcher m = LOG_PATTERN.matcher(line);
        if (!m.matches())
            return null;

        ParsedLog log = new ParsedLog();
        log.timestamp = m.group("timestamp");
        log.hostname = m.group("host");
        log.program = m.group("program");
        log.message = m.group("message");

        try {
            OffsetDateTime odt = OffsetDateTime.parse(log.timestamp);
            log.epochMillis = odt.toInstant().toEpochMilli();
        } catch (Exception e) {
            Logger.log(e);
            return null;
        }
        log.kvFields = KeyValueParser(log.message);

        return log;
    }

    private static Map<String, String> KeyValueParser(String message) {

        Map<String, String> fields = new HashMap<>();
        message = normalizeAuditMessage(message);
        Matcher m = KV_PATTERN.matcher(message);

        while (m.find()) {
            String key = m.group(1);
            String value = m.group(2);

            if ((value.startsWith("\"") && value.endsWith("\"")) ||
                    (value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }

            fields.put(key, value);
            if ("msg".equals(key) && value.contains("=")) {
                Matcher inner = KV_PATTERN.matcher(value);
                while (inner.find()) {
                    String ikey = inner.group(1);
                    String ivalue = inner.group(2);

                    if ((ivalue.startsWith("\"") && ivalue.endsWith("\"")) ||
                            (ivalue.startsWith("'") && ivalue.endsWith("'"))) {
                        ivalue = ivalue.substring(1, ivalue.length() - 1);
                    }

                    fields.put(ikey, ivalue);
                }
            }
        }
        return fields;
    }

    private static String normalizeAuditMessage(String msg) {

        if (msg == null)
            return null;

        msg = msg.replaceAll("res=(\\d)([A-Z])", "res=$1 $2");

        msg = msg.replace("old-auid", "old_auid");
        msg = msg.replace("OLD-AUID", "old_auid");

        msg = msg.replace("old-ses", "old_ses");
        msg = msg.replace("OLD-SES", "old_ses");

        return msg;
    }

}
