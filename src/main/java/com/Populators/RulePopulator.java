package com.Populators;

import com.DB.DBManager;
import com.Logger.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;


public class RulePopulator {

    public static void populateRulesToDB() {
        try (Connection con = DBManager.getConnection()) {

            InputStream xml = RulePopulator.class.getClassLoader().getResourceAsStream("validation-rules.xml");
            if (xml == null) {
                Logger.log("validation-rules.xml not found in resources folder");
                return;
            }

            try (PreparedStatement clearStmt = con.prepareStatement("DELETE FROM validation_rules")) {
                clearStmt.executeUpdate();
            }

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml);
            NodeList endpoints = doc.getElementsByTagName("endpoint");

            String insertSQL = "INSERT INTO validation_rules (route_id, param_name, param_type, required, minlength, maxlength, regex) VALUES ((SELECT route_id FROM routes WHERE path=?), ?, ?, ?, ?, ?, ? ) ON DUPLICATE KEY UPDATE param_type = VALUES(param_type), required = VALUES(required), minlength = VALUES(minlength), maxlength = VALUES(maxlength), regex = VALUES(regex)";
            try (PreparedStatement ps = con.prepareStatement(insertSQL)) {
                for (int i = 0; i < endpoints.getLength(); i++) {
                    Element endpoint = (Element) endpoints.item(i);
                    String path = endpoint.getAttribute("path");

                    NodeList params = endpoint.getElementsByTagName("param");
                    for (int j = 0; j < params.getLength(); j++) {
                        Element param = (Element) params.item(j);

                        ps.setString(1, path);
                        ps.setString(2, param.getAttribute("name"));
                        ps.setString(3, param.getAttribute("type"));
                        ps.setBoolean(4, Boolean.parseBoolean(param.getAttribute("required")));
                        ps.setObject(5, param.hasAttribute("minlength") ? Integer.parseInt(param.getAttribute("minlength")) : null);
                        ps.setObject(6, param.hasAttribute("maxlength") ? Integer.parseInt(param.getAttribute("maxlength")) : null);
                        ps.setString(7, param.hasAttribute("regex") ? param.getAttribute("regex") : null);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }

            Logger.log("Validation rules loaded into database successfully.");

        } catch (Exception e) {
            Logger.log("Error while populating validation rules: ", e);
        }
    }
}
