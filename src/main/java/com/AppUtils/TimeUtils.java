package com.AppUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class TimeUtils {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static long[] parseRange(String range) {
        String[] parts = range.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid time range format");
        }

        String startStr = parts[0];
        String endStr = parts[1];

        if (!endStr.contains("_")) {
            endStr = endStr.substring(0, 8) + "_" + endStr.substring(8);
        }

        LocalDateTime start = LocalDateTime.parse(startStr, FORMAT);
        LocalDateTime end = LocalDateTime.parse(endStr, FORMAT);

        long startMillis = start.atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        long endMillis = end.atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        return new long[]{ startMillis, endMillis };
    }
}
