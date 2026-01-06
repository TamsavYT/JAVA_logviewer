package com.Processor;

import java.io.File;

public class SplitFile {
    private final File file;
    private final String timeBucket;
    private final String startTimestamp;
    private final String endTimestamp;
    private int logCount;

    public SplitFile(File file, String timeBucket) {
        this.file = file;
        this.timeBucket = timeBucket;
        this.startTimestamp = null;
        this.endTimestamp = null;
        this.logCount = 0;
    }

    public SplitFile(File file, String timeBucket, String startTimestamp, String endTimestamp, int logCount) {
        this.file = file;
        this.timeBucket = timeBucket;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.logCount = logCount;
    }

    public File getFile() {
        return file;
    }

    public String getTimeBucket() {
        return timeBucket;
    }

    public String getFileName() {
        return file.getName();
    }

    public String getStartTimestamp() {
        return startTimestamp;
    }

    public String getEndTimestamp() {
        return endTimestamp;
    }

    public int getLogCount() {
        return logCount;
    }

    public void incrementLogCount() {
        this.logCount++;
    }

    @Override
    public String toString() {
        return "SplitFile{" +
                "file=" + file.getName() +
                ", timeBucket='" + timeBucket + '\'' +
                ", logCount=" + logCount +
                '}';
    }
}
