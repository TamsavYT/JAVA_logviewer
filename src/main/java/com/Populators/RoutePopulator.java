package com.Populators;

import com.DB.DBManager;
import com.Logger.Logger;
import org.w3c.dom.Element;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RoutePopulator {

    public static void populateRoutesToDB() {
        try
        {
            Connection con = DBManager.getConnection();
            InputStream xml = RoutePopulator.class.getClassLoader().getResourceAsStream("routes.xml");

            if (xml == null) {
                Logger.log("routes.xml not found in resources folder");
                return;
            }

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml);
            NodeList list = doc.getElementsByTagName("route");

            String insertSQL = "INSERT INTO routes (route_id, path, http_method, class_name, method_name, active) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE class_name = VALUES(class_name), method_name = VALUES(method_name), active= VALUES(active)";
            try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                for (int i = 0; i < list.getLength(); i++) {
                    Element e = (Element) list.item(i);
                    ps.setString(1, e.getAttribute("id"));
                    ps.setString(2, e.getAttribute("path"));
                    ps.setString(3, e.getAttribute("httpMethod"));
                    ps.setString(4, e.getAttribute("class"));
                    ps.setString(5, e.getAttribute("handler"));
                    ps.setBoolean(6, Boolean.parseBoolean(e.getAttribute("active")));
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            Logger.log("Routes populated successfully from XML.");
        } catch (Exception e) {
            Logger.log("Error populating routes: " ,e);
        }
    }
}
