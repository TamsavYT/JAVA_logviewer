package com.AppUtils;

import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

public class JsonUtil {
    public static void Senderror(HttpServletResponse resp, String message) throws IOException {
        JSONObject jsonresp = new JSONObject();
        jsonresp.put("status", "error");
        jsonresp.put("message",message);
        resp.setContentType("application/json");
        resp.getWriter().write(jsonresp.toString());
    }
    public static JSONObject error(String m){
        JSONObject jsonresp = new JSONObject();
        jsonresp.put("status", "error");
        jsonresp.put("message",m);
        return jsonresp;
    }
    public static JSONObject response(String m){
        JSONObject jsonresp = new JSONObject();
        jsonresp.put("status", "success");
        jsonresp.put("message",m);
        return jsonresp;
    }
    public static JSONObject fromRequest(HttpServletRequest req) {
        return new JSONObject(req.getAttribute("requestBody").toString());
    }
    public static JSONObject parse(HttpServletRequest req) {
        StringBuilder sb = new StringBuilder();

        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read request body", e);
        }

        return new JSONObject(sb.toString());
    }
}

