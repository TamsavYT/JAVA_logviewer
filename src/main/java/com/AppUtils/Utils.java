package com.AppUtils;

import com.DB.QueryBuilder;
import com.Logger.Logger;
import com.Model.User;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.sql.PreparedStatement;



public class Utils {
    public static JSONObject createUser(User user)
    {
        String sql = "INSERT INTO User_details (username, password) VALUES (?, ?)";


        PreparedStatement ps = QueryBuilder.prepare(sql, user.getUsername(), user.getPassword());
        if (ps != null) {
            return UserDAO.addUser(ps);
        }
        return JsonUtil.error("Failed to prepare database query");
    }


    public static JSONObject checkUser(User user)
    {
        String sql = "SELECT username FROM User_details WHERE username=? AND password=?";
        PreparedStatement query = QueryBuilder.prepare(sql, user.getUsername(),user.getPassword());
        if(query != null){
            return UserDAO.validateUser(query);
        }
        return JsonUtil.error("Invalid query to Db");

    }

    public static void createSession(HttpServletRequest req, JSONObject jsonresp, User user)
    {
        if (jsonresp.has("status") && jsonresp.getString("status").equals("success")) {
            HttpSession session = req.getSession(true);
            session.setAttribute("username", user.getUsername());
            session.setMaxInactiveInterval(24 * 60 * 60);
            Logger.log("Session created");
        }
    }

    public static JSONObject checkSession(HttpServletRequest req){
        JSONObject json = new JSONObject();
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("username") != null) {
            json.put("loggedin", true);
            json.put("user", session.getAttribute("username"));
        } else {
            json.put("loggedin", false);
            Logger.log("Session not found");
        }
        return json;
    }

    public static JSONObject terminateSession(HttpServletRequest req){
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
            Logger.log("Session terminated");
            Logger.log("user logged out!");
        }
        JSONObject jsonResp = new JSONObject();
        jsonResp.put("status","logged-out");
        return jsonResp;
    }
}
