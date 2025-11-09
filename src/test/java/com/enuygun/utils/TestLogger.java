package com.enuygun.utils;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

/**
 * Centralized logging utility using SLF4J
 * Provides a single point of logging configuration and formatting
 */
public class TestLogger {
    private static final Logger logger = LoggerFactory.getLogger("TestAutomation");
    
    private TestLogger() {
        // Utility class - prevent instantiation
    }
    
    public static void info(String message) {
        logger.info(message);
    }
    
    public static void info(String format, Object... args) {
        logger.info(format, args);
    }
    
    public static void debug(String message) {
        logger.debug(message);
    }
    
    public static void debug(String format, Object... args) {
        logger.debug(format, args);
    }
    
    public static void warn(String message) {
        logger.warn(message);
    }
    
    public static void warn(String format, Object... args) {
        logger.warn(format, args);
    }
    
    public static void error(String message) {
        logger.error(message);
    }
    
    public static void error(String format, Object... args) {
        logger.error(format, args);
    }
    
    public static void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
    
    public static void error(String format, Throwable throwable, Object... args) {
        logger.error(format, throwable);
    }
    
    public static void trace(String message) {
        logger.trace(message);
    }
    
    public static void trace(String format, Object... args) {
        logger.trace(format, args);
    }
}
