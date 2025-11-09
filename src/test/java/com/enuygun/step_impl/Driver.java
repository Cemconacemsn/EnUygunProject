package com.enuygun.step_impl;

import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;

public class Driver {
    private static WebDriver driver;
    private static final String BROWSER = System.getenv("BROWSER") != null 
            ? System.getenv("BROWSER") 
            : "chrome";

    public static WebDriver getDriver() {
        if (driver == null) {
            synchronized (Driver.class) {
                if (driver == null) {
                    initializeDriver();
                }
            }
        }
        return driver;
    }

    private static void initializeDriver() {
        try {
            TestLogger.info("Initializing WebDriver for browser: {}", BROWSER);
            TestReporter.trackMetric("Browser", BROWSER);
            
            switch (BROWSER.toLowerCase()) {
                case "chrome":
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments("--start-maximized");
                    chromeOptions.addArguments("--disable-notifications");
                    chromeOptions.addArguments("--remote-allow-origins=*");
                    driver = new ChromeDriver(chromeOptions);
                    TestLogger.info("ChromeDriver initialized successfully");
                    break;
                case "firefox":
                    WebDriverManager.firefoxdriver().setup();
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addArguments("--start-maximized");
                    driver = new FirefoxDriver(firefoxOptions);
                    TestLogger.info("FirefoxDriver initialized successfully");
                    break;
                case "edge":
                    WebDriverManager.edgedriver().setup();
                    EdgeOptions edgeOptions = new EdgeOptions();
                    edgeOptions.addArguments("--start-maximized");
                    driver = new EdgeDriver(edgeOptions);
                    TestLogger.info("EdgeDriver initialized successfully");
                    break;
                default:
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions defaultOptions = new ChromeOptions();
                    defaultOptions.addArguments("--start-maximized");
                    defaultOptions.addArguments("--disable-notifications");
                    defaultOptions.addArguments("--remote-allow-origins=*");
                    driver = new ChromeDriver(defaultOptions);
                    TestLogger.info("ChromeDriver initialized successfully (default)");
            }

            if (driver != null) {
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
                driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
                TestLogger.info("WebDriver timeouts configured");
            } else {
                throw new RuntimeException("Failed to initialize WebDriver - driver is null");
            }
        } catch (Exception e) {
            TestLogger.error("Error initializing WebDriver: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize WebDriver", e);
        }
    }

    public static void closeDriver() {
        if (driver != null) {
            try {
                TestLogger.info("Closing WebDriver...");
                driver.quit();
                TestLogger.info("WebDriver closed successfully");
            } catch (Exception e) {
                TestLogger.error("Error closing WebDriver: {}", e.getMessage(), e);
            } finally {
                driver = null;
                TestLogger.debug("WebDriver reference set to null");
            }
        }
    }

    public static boolean isDriverInitialized() {
        return driver != null;
    }
}
