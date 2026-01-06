package com.UploadHandler;

import com.AppUtils.JsonUtil;
import com.Logger.Logger;
import com.S3Client.S3ClientSingleton;
import org.json.JSONObject;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.File;

public class S3Uploader {

    private static final S3Client s3 = S3ClientSingleton.getClient();
    private static final String BUCKET = "learntostorelogs123";

    public static Boolean uploadLogs(File file, String fileName, String type) {
        JSONObject json = new JSONObject();
        try {
            String folder = type.equalsIgnoreCase("eventlog") ? "Eventlog" : "Syslog";
            String s3Key = buildS3Key(folder, fileName);

            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(BUCKET)
                    .key(s3Key)
                    .build();

            PutObjectResponse s3Resp = s3.putObject(putRequest, RequestBody.fromFile(file));

            Logger.log("File uploaded");
            json.put("fileName", fileName);
            json.put("bucket", BUCKET);
            json.put("ETag", s3Resp.eTag());
            json.put("versionId", s3Resp.versionId() != null ? s3Resp.versionId() : JSONObject.NULL);
            json.put("requestCharged", s3Resp.requestChargedAsString());
            json.put("httpStatusCode", s3Resp.sdkHttpResponse().statusCode());
            json.put("success", true);

        } catch (Exception e) {
            Logger.log("File not uploaded!");
            Logger.log(e);
            return false;
        }

        return true;

    }


    private static String buildS3Key(String folder, String fileName) {
        if (fileName.matches(".*_\\d{8}_\\d{4}\\.log")) {
            String datePart = fileName.substring(fileName.indexOf('_') + 1, fileName.indexOf('_') + 9);
            String year = datePart.substring(0, 4);
            String month = datePart.substring(4, 6);
            String day = datePart.substring(6, 8);

            return folder + "/" + year + "/" + month + "/" + day + "/" + fileName;
        }

        return folder + "/" + fileName;
    }

}
