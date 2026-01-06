package com.AppUtils;

import com.Logger.Logger;
import com.LuceneUtils.LuceneSearcher;
import org.apache.lucene.document.Document;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.List;
import java.util.Objects;

public class LogSearcher {

    public static JSONObject searchLogs(JSONObject body) {
        JSONObject response = new JSONObject();
        try {
            String logSource = body.optString("type", "syslog");
            String indexDir = "/tmp/log/lucene-index/"
                    + (logSource.equalsIgnoreCase("eventlog") ? "eventlog" : "syslog");
            LuceneSearcher searcher = new LuceneSearcher(indexDir);
            try {
                String query = body.getString("query");
                int limit = body.optInt("limit", Integer.MAX_VALUE);
                String timeRange = body.optString("timerange", null);
                String searchField = body.optString("key");
                if (Objects.equals(searchField, "")) {
                    searchField = "message";
                }
                List<Document> docs = searcher.search(query, timeRange, searchField, limit);
                JSONArray results;
                if (logSource.equalsIgnoreCase("eventlog")) {
                    results = getEventLogResults(docs);
                } else {
                    results = getSyslogResults(docs);
                }
                response.put("total", results.length());
                response.put("results", results);
            } catch (JSONException e) {
                Logger.log("Invalid Json format", e);
                return JsonUtil.error("Invalid Request");
            }
        } catch (Exception e) {
            Logger.log("Error creating Searcher!", e);
            return JsonUtil.error("Internal Server error");
        }
        return response;
    }

    private static JSONArray getEventLogResults(List<Document> docs) {
        JSONArray results = new JSONArray();
        for (Document d : docs) {
            JSONObject obj = new JSONObject();
            obj.put("TimeCreated", d.get("timestamp"));
            obj.put("Computer", d.get("hostname"));
            obj.put("Provider", d.get("program"));
            obj.put("EventID", d.get("EventID"));
            obj.put("ProcessID", d.get("ProcessID"));
            obj.put("ThreadID", d.get("ThreadID"));
            obj.put("Level", d.get("Level"));
            obj.put("Task", d.get("Task"));
            obj.put("Opcode", d.get("Opcode"));
            obj.put("Channel", d.get("Channel"));
            obj.put("RawXML", d.get("message"));

            results.put(obj);
        }
        return results;
    }

    private static JSONArray getSyslogResults(List<Document> docs) {
        JSONArray results = new JSONArray();
        for (Document d : docs) {
            JSONObject obj = new JSONObject();
            obj.put("timestamp", d.get("timestamp"));
            obj.put("hostname", d.get("hostname"));
            obj.put("program", d.get("program"));
            obj.put("message", d.get("message"));
            obj.put("type",d.get("type"));
            obj.put("raw", d.get("raw"));
            obj.put("res",d.get("res"));
            if (d.get("pid") != null)
                obj.put("pid", d.get("pid"));

            results.put(obj);
        }
        return results;
    }
}
