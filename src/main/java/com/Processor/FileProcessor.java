package com.Processor;

import com.Logger.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.List;

public class FileProcessor {

    public static ProcessingResult process(File uploadedFile, String logType) {
        Logger.log("Processing file: " + uploadedFile.getName() + " as " + logType);

        try {
            LogSplitter splitter = new LogSplitter();
            List<SplitFile> splitFiles = splitter.splitByHourlyTimestamp(uploadedFile, logType);

            Logger.log("File split into " + splitFiles.size() + " time-based chunks");

            return new ProcessingResult(splitFiles, true, null);

        } catch (Exception e) {
            Logger.log("Error processing file", e);
            return new ProcessingResult(null, false, e.getMessage());
        }
    }

    public static class ProcessingResult {
        private final List<SplitFile> splitFiles;
        private final boolean success;
        private final String errorMessage;

        public ProcessingResult(List<SplitFile> splitFiles, boolean success, String errorMessage) {
            this.splitFiles = splitFiles;
            this.success = success;
            this.errorMessage = errorMessage;
        }

        public List<SplitFile> getSplitFiles() {
            return splitFiles;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public int getSplitCount() {
            return splitFiles != null ? splitFiles.size() : 0;
        }

        public int getTotalLogCount() {
            if (splitFiles == null)
                return 0;
            return splitFiles.stream()
                    .mapToInt(SplitFile::getLogCount)
                    .sum();
        }

        public JSONObject toJSON() {
            JSONObject json = new JSONObject();
            json.put("success", success);

            if (success) {
                json.put("splitCount", getSplitCount());
                json.put("totalLogs", getTotalLogCount());

                JSONArray splits = new JSONArray();
                for (SplitFile sf : splitFiles) {
                    JSONObject splitInfo = new JSONObject();
                    splitInfo.put("fileName", sf.getFileName());
                    splitInfo.put("timeBucket", sf.getTimeBucket());
                    splitInfo.put("logCount", sf.getLogCount());
                    splits.put(splitInfo);
                }
                json.put("splits", splits);
            } else {
                json.put("error", errorMessage);
            }

            return json;
        }
    }
}
