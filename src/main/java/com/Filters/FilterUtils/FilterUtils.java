package com.Filters.FilterUtils;

import com.DB.DBManager;
import com.Logger.Logger;
import com.AppUtils.JsonUtil;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FilterUtils {
    private static final Map<String, Map<String, List<Map<String, String>>>> rules = new HashMap<>();

    public static Map<String, Map<String, List<Map<String, String>>>> loadFromDB() {
        Map<String, Map<String, List<Map<String, String>>>> rules = new HashMap<>();

        String sql = "SELECT r.path, r.http_method, v.param_name, v.param_type, v.required, v.minlength, v.maxlength " +
                "FROM validation_rules v " +
                "JOIN routes r ON v.route_id = r.route_id";

        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String path = rs.getString("path");
                String method = rs.getString("http_method");

                Map<String, String> param = new HashMap<>();
                param.put("name", rs.getString("param_name"));
                param.put("type", rs.getString("param_type"));
                param.put("required", String.valueOf(rs.getBoolean("required")));
                param.put("minlength", rs.getString("minlength"));
                param.put("maxlength", rs.getString("maxlength"));

                rules.computeIfAbsent(path, k -> new HashMap<>())
                        .computeIfAbsent(method, k -> new ArrayList<>())
                        .add(param);
            }

            Logger.log("Validation rules loaded from DB: " + rules.size());
        } catch (SQLException e) {
            Logger.log("Error loading validation rules: ", e);
        }

        return rules;
    }

    public static boolean processValidation(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String method = req.getMethod().toUpperCase();
        String path = req.getServletPath();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        String body = sb.toString();
        JSONObject jsonObj;
        try {
            jsonObj = new JSONObject(body);
        } catch (Exception e) {
            JsonUtil.Senderror(resp, "Invalid JSON format");
            return false;
        }
        JSONObject result = RequestValidator.validate(path, method, jsonObj);
        if (!result.getBoolean("valid")) {
            JsonUtil.Senderror(resp, result.getString("message"));
            return false;
        }
        req.setAttribute("requestBody", body);
        return true;
    }

    public static List<Map<String, String>> getRules(String path, String method) {
        return rules.getOrDefault(path, Collections.emptyMap()).get(method);
    }

}
