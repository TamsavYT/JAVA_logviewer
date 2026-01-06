package com.App;

import com.AppUtils.JsonUtil;
import com.AppUtils.UserUtils;
import com.Logger.Logger;
import com.AppUtils.Utils;
import com.Model.User;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;

public class Login {
    public static JSONObject Signin(HttpServletRequest req)
    {
            Logger.log("Login request recieved");
            JSONObject body = JsonUtil.fromRequest(req);
            User user = UserUtils.fromJson(body);
        JSONObject jsonResp = Utils.checkUser(user);
        Utils.createSession(req, jsonResp, user);

        return jsonResp;
    }

}
