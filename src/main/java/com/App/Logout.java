package com.App;

import com.AppUtils.Utils;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

public class Logout {
    public static JSONObject Signout(HttpServletRequest req) throws IOException {
        return Utils.terminateSession(req);
    }
}
