package com.AppUtils;

import com.DB.DBUtils;
import com.Logger.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

public class UserDAO {

    public static JSONObject validateUser(PreparedStatement query) {
        JSONObject resp;
        JSONArray resultArray = new JSONArray();
        ResultSet rs = null;

        try {
            rs = DBUtils.executeQuery(query);

            if (rs == null) {
                return JsonUtil.error("Database query failed");
            }

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            while (rs.next()) {
                JSONObject row = new JSONObject();
                for (int i = 1; i <= colCount; i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                resultArray.put(row);
            }

            if (!resultArray.isEmpty()) {
                resp = JsonUtil.response("Login successful");
                resp.put("user", resultArray.getJSONObject(0).getString("username"));
            } else {
                resp = JsonUtil.error("Invalid username or password");
            }

        } catch (SQLException e) {
            Logger.log("Error during user validation", e);
            resp = JsonUtil.error("Database error");
        } finally {
            try {
                if (rs != null) rs.close();
                if (query != null) query.close();
            } catch (SQLException e) {
                Logger.log("Error closing resources", e);
            }
        }

        return resp;
    }

    public static JSONObject addUser(PreparedStatement ps) {
        JSONObject resp = new JSONObject();

        try {
            int rows = DBUtils.executeUpdate(ps);

            if (rows > 0) {
                resp.put("status", "success");
            } else {
                resp = JsonUtil.error("Registration failed");
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                resp = JsonUtil.error("Username already exists");
            } else {
                resp = JsonUtil.error("Database error: " + e.getMessage());
            }
        }

        return resp;
    }

}
