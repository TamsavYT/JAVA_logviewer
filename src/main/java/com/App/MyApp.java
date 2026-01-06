package com.App;

import com.AppUtils.RouteLoader;
import com.AppUtils.RouteProcessor;
import org.json.JSONObject;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@MultipartConfig(fileSizeThreshold = 20 * 1024, // ---> 20KB
        maxFileSize = 1024 * 1024, // ---> 1MB
        maxRequestSize = 1024 * 1024 * 10 // -->10MB
)
@WebServlet(urlPatterns = { "/login", "/register", "/logout", "/sessioncheck", "/download", "/upload", "/search" })
public class MyApp extends HttpServlet {
    private Map<String, RouteLoader.RouteInfo> routeMap = new HashMap<>();

    @Override
    public void init() throws ServletException {
        super.init();
        routeMap = RouteLoader.loadFromDB();
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        JSONObject jsonResp = RouteProcessor.process(routeMap, req, resp);


        if (!resp.isCommitted()) {
            resp.setContentType("application/json");
            resp.getWriter().write(jsonResp.toString());
        }
    }

}
