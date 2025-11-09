package com.enuygun.utils;

import com.thoughtworks.gauge.Gauge;
import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import com.thoughtworks.gauge.datastore.SpecDataStore;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Test reporting utility for Gauge framework
 * Provides screenshot capture, step reporting, and test metrics
 */
public class TestReporter {
    private static final Map<String, Object> testMetrics = new HashMap<>();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private TestReporter() {
        // Utility class - prevent instantiation
    }
    
    public static void captureScreenshot(WebDriver driver, String description) {
        try {
            if (driver != null && driver instanceof TakesScreenshot) {
                Gauge.captureScreenshot();
                TestLogger.info("Screenshot captured: {}", description);
            }
        } catch (Exception e) {
            TestLogger.error("Failed to capture screenshot: {}", e.getMessage());
        }
    }
    
    public static void captureScreenshot(WebDriver driver) {
        captureScreenshot(driver, "Screenshot at " + LocalDateTime.now().format(formatter));
    }
    
    public static void reportStep(String stepName, String status, String message) {
        try {
            String stepInfo = String.format("[%s] %s: %s", status.toUpperCase(), stepName, message);
            TestLogger.info(stepInfo);
            
            // Store step information in Gauge data store
            ScenarioDataStore.put("lastStep", stepInfo);
            ScenarioDataStore.put("lastStepStatus", status);
        } catch (Exception e) {
            TestLogger.error("Failed to report step: {}", e.getMessage());
        }
    }
    
    public static void reportStepSuccess(String stepName, String message) {
        reportStep(stepName, "PASS", message);
    }
    
    public static void reportStepFailure(String stepName, String message) {
        reportStep(stepName, "FAIL", message);
    }
    
    public static void reportStepWarning(String stepName, String message) {
        reportStep(stepName, "WARN", message);
    }
    
    public static void addMessage(String message) {
        try {
            Gauge.writeMessage(message);
            TestLogger.info("Report message added: {}", message);
        } catch (Exception e) {
            TestLogger.error("Failed to add message to report: {}", e.getMessage());
        }
    }
    
    public static void addDataTable(String tableName, Map<String, String> data) {
        try {
            StringBuilder table = new StringBuilder();
            table.append("\n").append(tableName).append(":\n");
            table.append(String.format("%-30s | %s\n", "Key", "Value"));
            table.append("----------------------------------------\n");
            
            for (Map.Entry<String, String> entry : data.entrySet()) {
                table.append(String.format("%-30s | %s\n", entry.getKey(), entry.getValue()));
            }
            
            Gauge.writeMessage(table.toString());
            TestLogger.debug("Data table added to report: {}", tableName);
        } catch (Exception e) {
            TestLogger.error("Failed to add data table to report: {}", e.getMessage());
        }
    }
    
    public static void trackMetric(String metricName, Object value) {
        testMetrics.put(metricName, value);
        TestLogger.debug("Metric tracked: {} = {}", metricName, value);
    }
    
    public static Object getMetric(String metricName) {
        return testMetrics.get(metricName);
    }
    
    public static void storeScenarioData(String key, Object value) {
        ScenarioDataStore.put(key, value);
        TestLogger.debug("Scenario data stored: {} = {}", key, value);
    }
    
    public static Object getScenarioData(String key) {
        return ScenarioDataStore.get(key);
    }
    
    public static void storeSpecData(String key, Object value) {
        SpecDataStore.put(key, value);
        TestLogger.debug("Spec data stored: {} = {}", key, value);
    }
    
    public static Object getSpecData(String key) {
        return SpecDataStore.get(key);
    }
    
    public static void reportSummary() {
        try {
            StringBuilder summary = new StringBuilder();
            summary.append("\n=== Test Execution Summary ===\n");
            summary.append("Timestamp: ").append(LocalDateTime.now().format(formatter)).append("\n");
            summary.append("Metrics:\n");
            
            for (Map.Entry<String, Object> entry : testMetrics.entrySet()) {
                summary.append(String.format("  %s: %s\n", entry.getKey(), entry.getValue()));
            }
            
            Gauge.writeMessage(summary.toString());
            TestLogger.info("Test execution summary reported");
        } catch (Exception e) {
            TestLogger.error("Failed to report summary: {}", e.getMessage());
        }
    }
    
    public static void clearMetrics() {
        testMetrics.clear();
        TestLogger.debug("Test metrics cleared");
    }
}

