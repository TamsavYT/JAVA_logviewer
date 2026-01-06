package com.App;

import com.AppUtils.JsonUtil;
import com.AppUtils.LogSearcher;
import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;

public class Searcher {
    public static JSONObject search(HttpServletRequest req){
        JSONObject body = JsonUtil.parse(req);

        return LogSearcher.searchLogs(body);
    }
}
