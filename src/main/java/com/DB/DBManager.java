package com.DB;

import com.Logger.Logger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBManager {

    private static final String DBurl = "jdbc:mysql://localhost:3306/userinfo";
    private static final String DBuser = "root";
    private static final String DBpass = "root";
    private static Connection con;

    private DBManager() {}
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Logger.log("MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            Logger.log("MySQL JDBC Driver not found: ", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (con == null || con.isClosed()) {
            con = DriverManager.getConnection(DBurl, DBuser, DBpass);
        }
        return con;
    }
}
