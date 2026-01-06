package com.App;

import com.AppUtils.JsonUtil;
import com.DownloadHandler.S3Downloader;
import com.Logger.Logger;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Downloader {
    public static void downloadLogs(HttpServletRequest request, HttpServletResponse response) {
        try {
            JSONObject body = JsonUtil.parse(request);
            Logger.log("Download request: " + body.toString());

            String timeStamp = body.getString("timestamp");
            String type = body.getString("logType");

            S3Downloader.streamLogsToResponse(response, timeStamp, type);

        } catch (Exception e) {
            Logger.log("Error in downloadLogs", e);
            try {
                if (!response.isCommitted()) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
                }
            } catch (Exception ex) {
                Logger.log("Error sending error response", ex);
            }
        }
    }

}
