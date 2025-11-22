package com.parking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton Logger utility for system-wide logging
 */
public class Logger {
    private static Logger instance;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private Logger() {
        // Private constructor for singleton
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    /**
     * Log info message
     */
    public void info(String message) {
        log("INFO", message);
    }
    
    /**
     * Log warning message
     */
    public void warn(String message) {
        log("WARN", message);
    }
    
    /**
     * Log error message
     */
    public void error(String message) {
        log("ERROR", message);
    }
    
    /**
     * Log debug message
     */
    public void debug(String message) {
        log("DEBUG", message);
    }
    
    /**
     * Internal log method
     */
    private void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        System.out.println("[" + timestamp + "] [" + level + "] " + message);
    }
}
