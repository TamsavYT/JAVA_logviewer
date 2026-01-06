package com.App;

import com.AppUtils.Utils;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;


public class SessionCheck {
    public static JSONObject Check(HttpServletRequest req)
    {
        return Utils.checkSession(req);
    }
}
