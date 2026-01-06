package com.Init;

import com.Populators.RoutePopulator;
import com.Populators.RulePopulator;
import com.Logger.Logger;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Logger.log("Application startup: loading XML data into database...");
        try {
            RoutePopulator.populateRoutesToDB();
            RulePopulator.populateRulesToDB();
            Logger.log("Routes and validation rules loaded successfully.");
        } catch (Exception e) {
            Logger.log("Startup error: ",e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

        Logger.log("Application shutting down...");
    }
}
