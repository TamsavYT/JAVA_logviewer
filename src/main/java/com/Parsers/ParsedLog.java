package com.Parsers;

import java.util.Map;

public class ParsedLog {
    public String timestamp;
    public long epochMillis;
    public String hostname;
    public String program;
    public String type;
    public String message;
    public Map<String, String> kvFields;
}

