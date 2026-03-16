package com.DownloadHandler;

import com.AppUtils.JsonUtil;
import com.Logger.Logger;
import com.S3Client.S3ClientSingleton;
import org.json.JSONArray;
import org.json.JSONObject;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class S3Downloader {

    private static final String BUCKET = "learntostorelogs123";
    private static final S3Client s3 = S3ClientSingleton.getClient();

    public static void streamLogsToResponse(
            HttpServletResponse response,
            String timestamp,
            String type) throws IOException {

        try {
            if (timestamp == null || !timestamp.contains("-")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write(JsonUtil.error("Timestamp must be FROM-TO").toString());
                return;
            }

            String[] times = timestamp.split("-");
            String fromTs = times[0];
            String toTs = times[1];

            List<String> matchedKeys = findMatchingKeys(fromTs, toTs, type);

            if (matchedKeys.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setContentType("application/json");
                response.getWriter()
                        .write(JsonUtil.error("no logs are found in this specific timestamp").toString());
                Logger.log("No logs found for timestamp: " + timestamp + ", type: " + type);
                return;
            }

            Logger.log("Found " + matchedKeys.size() + " matching log files");

            streamAsZip(response, matchedKeys);

        } catch (Exception e) {
            Logger.log("Error streaming logs", e);
            if (!response.isCommitted()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                response.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }


    private static void streamAsZip(
            HttpServletResponse response,
            List<String> s3Keys) throws IOException {

        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=\"logs.zip\"");

        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            for (String key : s3Keys) {
                GetObjectRequest getRequest = GetObjectRequest.builder()
                        .bucket(BUCKET)
                        .key(key)
                        .build();

                try (ResponseInputStream<GetObjectResponse> s3Object = s3.getObject(getRequest)) {
                    String fileName = key.substring(key.lastIndexOf("/") + 1);

                    ZipEntry entry = new ZipEntry(fileName);
                    zos.putNextEntry(entry);

                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = s3Object.read(buffer)) != -1) {
                        zos.write(buffer, 0, bytesRead);
                    }

                    zos.closeEntry();
                    Logger.log("Added to ZIP: " + fileName);
                }
            }

            zos.finish();
            Logger.log("Successfully created ZIP with " + s3Keys.size() + " files");
        }
    }


    private static List<String> findMatchingKeys(String fromTs, String toTs, String type) {
        List<String> matchedKeys = new ArrayList<>();

        try {
            String prefix = (type.equalsIgnoreCase("eventlog") ? "Eventlog" : "Syslog") + "/";

            ListObjectsV2Request listReq = ListObjectsV2Request.builder()
                    .bucket(BUCKET)
                    .prefix(prefix)
                    .build();

            ListObjectsV2Response listRes = s3.listObjectsV2(listReq);

            for (S3Object obj : listRes.contents()) {
                String key = obj.key();
                String fileName = key.substring(key.lastIndexOf("/") + 1);

                int underscore = fileName.indexOf("_");
                int dot = fileName.lastIndexOf(".log");

                if (underscore == -1 || dot == -1)
                    continue;

                String fileTs = fileName.substring(underscore + 1, dot);

                if (fileTs.compareTo(fromTs) >= 0 && fileTs.compareTo(toTs) <= 0) {
                    matchedKeys.add(key);
                }
            }
        } catch (Exception e) {
            Logger.log("Error finding matching keys", e);
        }

        return matchedKeys;
    }

    public static JSONObject downloadLogs(
            String timestamp,
            String type) {

        JSONObject json = new JSONObject();

        if (timestamp == null || !timestamp.contains("-")) {
            json.put("status", "ERROR");
            json.put("message", "Timestamp must be FROM-TO");
            return json;
        }

        String[] times = timestamp.split("-");
        String fromTs = times[0];
        String toTs = times[1];

        List<String> matchedKeys = new ArrayList<>();

        try {
            String prefix = (type.equalsIgnoreCase("eventlog") ? "Eventlog" : "Syslog") + "/";

            ListObjectsV2Request listReq = ListObjectsV2Request.builder()
                    .bucket(BUCKET)
                    .prefix(prefix)
                    .build();

            ListObjectsV2Response listRes = s3.listObjectsV2(listReq);

            for (S3Object obj : listRes.contents()) {

                String key = obj.key();

                String fileName = key.substring(key.lastIndexOf("/") + 1);

                int underscore = fileName.indexOf("_");
                int dot = fileName.lastIndexOf(".log");

                if (underscore == -1 || dot == -1)
                    continue;

                String fileTs = fileName.substring(underscore + 1, dot);

                if (fileTs.compareTo(fromTs) >= 0 &&
                        fileTs.compareTo(toTs) <= 0) {

                    matchedKeys.add(key);

                }
            }
            JSONArray presignedUrls = S3Downloader.generatePresignedUrls(matchedKeys);
            if (!presignedUrls.isEmpty()) {

                json.put("status", "success");
                json.put("count", matchedKeys.size());
                json.put("keys_url", presignedUrls);
            } else {
                json.put("status", "error");
                json.put("message", "No Logs found!");
                Logger.log("NO Logs Found!");
            }
        } catch (Exception e) {
            json.put("status", "ERROR");
            json.put("message", e.toString());
        }

        return json;
    }

    private static JSONArray generatePresignedUrls(List<String> matchedKeys) {
        JSONArray urls = new JSONArray();

        try (S3Presigner presigner = S3Presigner.builder().region(Region.AP_SOUTHEAST_2).build()) {
            for (String key : matchedKeys) {
                GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                        .bucket(BUCKET)
                        .key(key)
                        .responseContentDisposition("attachment")
                        .build();

                GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                        .getObjectRequest(getObjectRequest)
                        .signatureDuration(Duration.ofMinutes(2))
                        .build();

                URL url = presigner.presignGetObject(presignRequest).url();
                JSONObject keys = new JSONObject();
                keys.put(key, url);
                urls.put(keys);
            }
        }

        return urls;
    }

}
