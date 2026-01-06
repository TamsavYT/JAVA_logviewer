package com.App;

import com.AppUtils.JsonUtil;
import com.AppUtils.UserUtils;
import com.AppUtils.Utils;
import com.Model.User;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;

public class Register{
    public static JSONObject Signup(HttpServletRequest req) {
        JSONObject body = JsonUtil.fromRequest(req);
        User user = UserUtils.fromJson(body);
        JSONObject jsonResp = Utils.createUser(user);
        Utils.createSession(req, jsonResp, user);
        return jsonResp;
    }

}
