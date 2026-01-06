package com.Receiver;

import com.AppUtils.JsonUtil;
import com.AppUtils.LogIndexer;
import com.Logger.Logger;
import com.Processor.FileProcessor;
import com.Processor.SplitFile;
import com.UploadHandler.S3Uploader;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class FileReceiver {
    public static JSONObject handleFileUpload(HttpServletRequest req) {
        JSONObject resp;
        try {
            Part filePart = req.getPart("file");
            if (filePart == null || filePart.getSize() == 0) {
                resp = JsonUtil.error("No Files uploaded");
                return resp;
            }

            String fileName = filePart.getSubmittedFileName();
            File uploadsDir = new File("/tmp/uploads");
            if (uploadsDir.mkdirs()) {
                Logger.log("Directory created!");
            }
            File file = new File(uploadsDir, fileName);

            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            if (fileName.endsWith(".zip")) {
                String logType = detectLogType(fileName);
                return handleZip(file, uploadsDir, logType);
            }
            String logType = detectLogType(fileName);

            FileProcessor.ProcessingResult result = FileProcessor.process(file, logType);

            if (!result.isSuccess()) {
                return JsonUtil.error("Error processing file: " + result.getErrorMessage());
            }

            int successCount = 0;
            for (SplitFile splitFile : result.getSplitFiles()) {
                try {
                    LogIndexer.indexLog(splitFile.getFile().getAbsolutePath(), logType);
                    if (S3Uploader.uploadLogs(splitFile.getFile(), splitFile.getFileName(), logType)) {
                        successCount++;
                    }
                } catch (Exception e) {
                    Logger.log("Error processing split file: " + splitFile.getFileName(), e);
                }
            }

            JSONObject response = JsonUtil.response("File processed successfully");
            response.put("splitCount", result.getSplitCount());
            response.put("uploadedCount", successCount);
            response.put("totalLogs", result.getTotalLogCount());
            return response;
        } catch (Exception e) {
            resp = JsonUtil.error("internal server error");
            Logger.log(e);
            return resp;
        }
    }

    private static JSONObject handleZip(File zipFile, File extractDir, String defaultLogType) {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile.toPath()))) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {

                if (entry.isDirectory())
                    continue;

                File outFile = new File(extractDir, entry.getName());
                if (outFile.getParentFile().mkdirs()) {
                    Logger.log("Directory creates!");
                }

                Files.copy(zis, outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                String entryType = detectLogType(entry.getName());


                if ("syslog".equals(entryType) && "eventlog".equals(defaultLogType)) {
                    entryType = "eventlog";
                }

                FileProcessor.ProcessingResult result = FileProcessor.process(outFile, entryType);

                if (result.isSuccess()) {
                    for (SplitFile splitFile : result.getSplitFiles()) {
                        try {
                            LogIndexer.indexLog(splitFile.getFile().getAbsolutePath(), entryType);
                            S3Uploader.uploadLogs(splitFile.getFile(), splitFile.getFileName(), entryType);
                        } catch (Exception ex) {
                            Logger.log("Error processing split from ZIP: " + splitFile.getFileName(), ex);
                        }
                    }
                } else {
                    Logger.log("Failed to process extracted file: " + outFile.getName());
                }
            }

            return JsonUtil.response("ZIP logs uploaded and processed successfully");

        } catch (Exception e) {
            Logger.log(e);
            return JsonUtil.error("Failed to process ZIP file");
        }
    }

    private static String detectLogType(String fileName) {
        if (fileName == null)
            return "syslog";
        String lower = fileName.toLowerCase();
        if (lower.contains("eventlog") || lower.endsWith(".xml"))
            return "eventlog";
        return "syslog";
    }
}
