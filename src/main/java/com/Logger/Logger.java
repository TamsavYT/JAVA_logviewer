package com.Logger;

import java.io.PrintWriter;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.FileWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

public class Logger {

    private static final String LOG_FILE_PATH =
            "/home/gowri-nts0113/Learn Java/LoginPage/src/main/java/com/Logger/Logs.txt";

    public static void log(String message) {
        writeLog(message, null);
    }

    public static void log(Exception e) {
        writeLog(null, e);
    }

    public static void log(String message, Exception e) {
        writeLog(message, e);
    }

    private static void writeLog(String message, Exception e) {
        File logFile = new File(LOG_FILE_PATH);

        try {
            if (!logFile.exists()) {
                try{
                    if(logFile.createNewFile()){
                        System.out.println("Logger created");
                    }
                }catch (IOException ioException){
                    Logger.log(ioException);

                }
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(logFile, true))) {
                String timestamp = LocalDateTime.now().toString();
                bw.write("[" + timestamp + "] ");

                if (message != null) {
                    bw.write(message);
                    bw.newLine();
                }

                if (e != null) {
                    bw.write("Exception: " + e.getClass().getName() + " - " + e.getMessage());
                    bw.newLine();

                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    bw.write(sw.toString());
                    bw.newLine();
                }

                bw.flush();
            }

        } catch (IOException ioException) {
            System.err.println("Failed to write log: " + ioException.getMessage());
        }
    }
}
