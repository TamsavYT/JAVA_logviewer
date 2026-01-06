package com.Filters;

import com.Filters.FilterUtils.FilterUtils;
import com.Logger.Logger;
import javax.servlet.FilterChain;
import javax.servlet.Filter;
import javax.servlet.FilterConfig;
import javax.servlet.ServletRequest;
import javax.servlet.ServletException;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter(urlPatterns = {"/login", "/register"})
public class JsonValidationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        Logger.log("Initializing JsonValidationFilter...");
        FilterUtils.loadFromDB();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        Logger.log("Validating request: " + req.getServletPath() + " [" + req.getMethod() + "]");
        boolean isValid = FilterUtils.processValidation(req, resp);
        if (!isValid) {
            return;
        }

        chain.doFilter(req, resp);
    }
}
