package com.Parsers;

import com.Logger.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.Instant;
import java.util.HashMap;

public class EventLogParser {

    public static ParsedLog parse(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return null;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xml)));
            doc.getDocumentElement().normalize();

            ParsedLog log = new ParsedLog();
            log.kvFields = new HashMap<>();

            NodeList systemList = doc.getElementsByTagName("System");
            if (systemList.getLength() > 0) {
                Element system = (Element) systemList.item(0);

                NodeList providerList = system.getElementsByTagName("Provider");
                if (providerList.getLength() > 0) {
                    Element provider = (Element) providerList.item(0);
                    log.program = provider.getAttribute("Name");
                }

                NodeList eventIDList = system.getElementsByTagName("EventID");
                if (eventIDList.getLength() > 0) {
                    log.kvFields.put("EventID", eventIDList.item(0).getTextContent());
                }

                NodeList timeCreatedList = system.getElementsByTagName("TimeCreated");
                if (timeCreatedList.getLength() > 0) {
                    Element timeCreated = (Element) timeCreatedList.item(0);
                    String sysTime = timeCreated.getAttribute("SystemTime");
                    log.timestamp = sysTime;
                    try {
                        Instant instant = Instant.parse(sysTime);
                        log.epochMillis = instant.toEpochMilli();
                    } catch (Exception e) {
                        Logger.log(e);
                    }
                }

                NodeList computerList = system.getElementsByTagName("Computer");
                if (computerList.getLength() > 0) {
                    log.hostname = computerList.item(0).getTextContent();
                }
                NodeList executionList = system.getElementsByTagName("Execution");
                if (executionList.getLength() > 0) {
                    Element execution = (Element) executionList.item(0);
                    String pid = execution.getAttribute("ProcessID");
                    if (pid != null && !pid.isEmpty()) {
                        log.kvFields.put("ProcessID", pid);
                    }
                    String tid = execution.getAttribute("ThreadID");
                    if (tid != null && !tid.isEmpty()) {
                        log.kvFields.put("ThreadID", tid);
                    }
                }

                String[] fields = { "Level", "Task", "Opcode", "Channel" };
                for (String field : fields) {
                    NodeList list = system.getElementsByTagName(field);
                    if (list.getLength() > 0) {
                        log.kvFields.put(field, list.item(0).getTextContent());
                    }
                }
            }

            NodeList eventDataList = doc.getElementsByTagName("EventData");
            if (eventDataList.getLength() > 0) {
                Element eventData = (Element) eventDataList.item(0);
                NodeList dataList = eventData.getElementsByTagName("Data");
                for (int i = 0; i < dataList.getLength(); i++) {
                    Node node = dataList.item(i);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element element = (Element) node;
                        String name = element.getAttribute("Name");
                        String value = element.getTextContent();
                        if (name != null && !name.isEmpty()) {
                            log.kvFields.put(name, value);
                        }
                    }
                }
            }
            log.message = xml;

            return log;

        } catch (Exception e) {
            Logger.log(e);
            return null;
        }
    }
}
