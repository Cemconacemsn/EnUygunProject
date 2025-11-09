package com.enuygun.step_impl;

import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import com.thoughtworks.gauge.AfterScenario;
import com.thoughtworks.gauge.BeforeScenario;
import org.openqa.selenium.WebDriver;

public class BaseSteps {
    protected static WebDriver driver;

    @BeforeScenario
    public void setUp() {
        TestLogger.info("Setting up driver for scenario...");
        TestReporter.reportStep("Setup", "INFO", "Initializing WebDriver");
        driver = Driver.getDriver();  // Driver initialize edilir
        if (driver == null) {
            TestLogger.error("WebDriver initialization failed in BaseSteps!");
            throw new RuntimeException("WebDriver initialization failed in BaseSteps!");
        }
        TestReporter.reportStepSuccess("Setup", "WebDriver initialized successfully");
    }

    @AfterScenario
    public void tearDown() {
        TestLogger.info("Tearing down after scenario...");
        TestReporter.reportStep("Teardown", "INFO", "Closing WebDriver");
        Driver.closeDriver();
        TestReporter.reportSummary();
    }
}
