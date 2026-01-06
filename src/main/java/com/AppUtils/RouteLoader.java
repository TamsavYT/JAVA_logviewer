package com.AppUtils;

import com.DB.DBManager;
import com.Logger.Logger;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

public class RouteLoader {

    public static Map<String, RouteInfo> loadFromDB() {
        Map<String, RouteInfo> routeMap = new HashMap<>();

        String sql = "SELECT path, class_name, method_name FROM routes";

        try (Connection con = DBManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String path = rs.getString("path");
                String className = rs.getString("class_name");
                String methodName = rs.getString("method_name");

                routeMap.put(path, new RouteInfo(className, methodName));
            }

            Logger.log("Routes loaded from DB: " + routeMap.size());
        } catch (SQLException e) {
            Logger.log("Error loading routes from DB: " ,e);
        }

        return routeMap;
    }

    public static class RouteInfo {
        public String Class;
        public String Method;
        public RouteInfo(String c, String m) {
            this.Class = c;
            this.Method = m;
        }
    }
}
