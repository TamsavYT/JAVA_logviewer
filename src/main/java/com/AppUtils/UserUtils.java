package com.AppUtils;

import com.Model.User;
import org.json.JSONObject;

public class UserUtils {
    public static User fromJson(JSONObject json) {
        User user = new User();
        user.setUsername(json.optString("username"));
        user.setPassword(json.optString("password"));
        return user;
    }
}
