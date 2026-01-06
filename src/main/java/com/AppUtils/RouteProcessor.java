package com.AppUtils;

import com.Logger.Logger;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

public class RouteProcessor {

    public static JSONObject process(Map<String, RouteLoader.RouteInfo> routeMap, HttpServletRequest req,
            HttpServletResponse resp) {
        String path = req.getServletPath();

        RouteLoader.RouteInfo route = routeMap.get(path);
        if (route == null) {
            Logger.log("No route found for path: " + path);
            return JsonUtil.error("Requested endpoint not found");
        }

        try {
            Class<?> clazz = Class.forName(route.Class);
            Method method = null;
            boolean usesResponse = false;


            try {
                method = clazz.getDeclaredMethod(route.Method, HttpServletRequest.class, HttpServletResponse.class);
                usesResponse = true;
                Logger.log("Found streaming method: " + path + " -> " + route.Class + "." + route.Method);
            } catch (NoSuchMethodException e) {
                method = clazz.getDeclaredMethod(route.Method, HttpServletRequest.class);
                Logger.log("Found standard method: " + path + " -> " + route.Class + "." + route.Method);
            }

            Logger.log("Processing route: " + path + " -> " + route.Class + "." + route.Method);

            Object result;
            if (usesResponse) {
                result = method.invoke(null, req, resp);
                if (result == null) {
                    return JsonUtil.response("Download initiated");
                }
            } else {
                result = method.invoke(null, req);
            }

            if (result instanceof JSONObject) {
                return (JSONObject) result;
            } else {
                Logger.log("Handler did not return JSONObject for route: " + path);
                return JsonUtil.error("Invalid response format");
            }

        } catch (InvocationTargetException e) {
            Logger.log(e);
            Logger.log("Method invoke failed");
            return JsonUtil.error("Internal server error");

        } catch (ClassNotFoundException e) {
            Logger.log("Handler class not found: " + route.Class);
            return JsonUtil.error("handler missing");

        } catch (NoSuchMethodException e) {
            Logger.log("Handler method not found: " + route.Method + " in " + route.Class);
            return JsonUtil.error("method missing");

        } catch (IllegalAccessException e) {
            Logger.log("Cannot access method: " + route.Method + " in " + route.Class);
            return JsonUtil.error("Access error");

        } catch (Exception e) {
            Logger.log("Unexpected error while processing " + path + ": " + e.getMessage());
            return JsonUtil.error("Unexpected server error");
        }
    }

}
