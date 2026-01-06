package com.App;

import com.Receiver.FileReceiver;
import org.json.JSONObject;
import javax.servlet.http.HttpServletRequest;

public class Uploader {
    public static JSONObject uploadLogs(HttpServletRequest req){
        return FileReceiver.handleFileUpload(req);
    }

}
