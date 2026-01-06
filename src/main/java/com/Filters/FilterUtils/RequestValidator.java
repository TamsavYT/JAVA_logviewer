package com.Filters.FilterUtils;

import org.json.JSONObject;
import java.util.List;
import java.util.Map;

public class RequestValidator {

    public static JSONObject validate(String path, String method, JSONObject jsonObj)
    {
        JSONObject result = new JSONObject();
        result.put("valid", true);

        List<Map<String, String>> params = FilterUtils.getRules(path, method);
        if (params == null)
        {
            result.put("valid", true);
            return result;
        }

        for (Map<String, String> rule : params)
        {
            String name = rule.get("name");
            boolean required = Boolean.parseBoolean(rule.get("required"));

            if (required && !jsonObj.has(name))
            {
                return fail("Missing required field: " + name);
            }

            String value = jsonObj.optString(name, "");
            int min = Integer.parseInt(rule.getOrDefault("minlength", "0"));
            int max = Integer.parseInt(rule.getOrDefault("maxlength", "9999"));

            if (value.length() < min || value.length() > max)
            {
                return fail("Invalid length for " + name + ": must be between " + min + " and " + max);
            }
        }
        return result;
    }

    private static JSONObject fail(String message)
    {
        JSONObject res = new JSONObject();
        res.put("valid", false);
        res.put("message", message);
        return res;
    }
}
