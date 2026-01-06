package com.DB;

import com.Logger.Logger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBUtils {

    public static ResultSet executeQuery(PreparedStatement ps) throws SQLException {
        try {
            return ps.executeQuery();
        } catch (SQLException e) {
            Logger.log("SQL Query exception", e);
            throw e;
        }
    }

    public static int executeUpdate(PreparedStatement ps) throws SQLException {
        try (PreparedStatement PS = ps) {
            return PS.executeUpdate();
        } catch (SQLException e) {
            Logger.log("SQL Update exception", e);
            throw e;
        }
    }
}
