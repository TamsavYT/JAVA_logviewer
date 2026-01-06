package com.DB;

import com.Logger.Logger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class QueryBuilder {

    public static PreparedStatement prepare(String sql, Object... params) {
        try {
            Connection con = DBManager.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            Logger.log("statement prepared");
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    ps.setObject(i + 1, params[i]);
                }
            }

            return ps;

        } catch (SQLException e) {
            Logger.log("SQL Exception while preparing statement: " + e.getMessage());
            return null;
        }
    }
}
