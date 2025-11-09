package com.enuygun.step_impl;

import com.enuygun.utils.LocatorReader;
import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import com.thoughtworks.gauge.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class NavigationSteps extends BaseSteps {

    private WebDriverWait getWait() {
        if (driver == null) {
            throw new RuntimeException("Driver is not initialized. Cannot create WebDriverWait.");
        }
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @Step("Navigate to <url>")
    public void navigateTo(String url) {
        if (driver == null) {
            driver = Driver.getDriver(); // Gerekirse tekrar al
        }

        if (driver == null) {
            throw new RuntimeException("Driver is not initialized. Cannot navigate to: " + url);
        }

        TestLogger.info("Navigating to: {}", url);
        TestReporter.reportStep("Navigate", "INFO", "Navigating to " + url);
        driver.get(url);
        TestReporter.reportStepSuccess("Navigate", "Successfully navigated to " + url);
    }

    @Step("Verify page is opened")
    public void verifyPageIsOpened() {
        TestLogger.info("Verifying page is opened...");
        if (driver == null) {
            throw new RuntimeException("Driver is not initialized. Cannot verify page.");
        }
        
        try {
            // Wait for page to load and check if page title is not empty
            getWait().until(ExpectedConditions.not(ExpectedConditions.titleIs("")));
            String pageTitle = driver.getTitle();
            if (pageTitle == null || pageTitle.isEmpty()) {
                throw new RuntimeException("Page title is empty - page might not be loaded");
            }
            TestLogger.info("Page title: {}", pageTitle);
            
            // Check if page URL is not empty
            String currentUrl = driver.getCurrentUrl();
            if (currentUrl == null || currentUrl.isEmpty()) {
                throw new RuntimeException("Page URL is empty - page might not be loaded");
            }
            TestLogger.info("Page URL: {}", currentUrl);
            
            // Check if page source is loaded
            String pageSource = driver.getPageSource();
            if (pageSource == null || pageSource.length() < 100) {
                throw new RuntimeException("Page source is not loaded properly");
            }
            
            TestLogger.info("Page verified successfully");
            TestReporter.reportStepSuccess("Verify Page", "Page verified: " + pageTitle);
            TestReporter.captureScreenshot(driver, "Page verified");
        } catch (Exception e) {
            TestLogger.error("Error verifying page: {}", e.getMessage(), e);
            TestReporter.reportStepFailure("Verify Page", "Page verification failed: " + e.getMessage());
            TestReporter.captureScreenshot(driver, "Page verification failed");
            throw new RuntimeException("Page verification failed: " + e.getMessage(), e);
        }
    }

    @Step("Accept cookies if present")
    public void acceptCookiesIfPresent() {
        TestLogger.info("Checking for cookie consent banner...");
        
        // Get cookie accept button locators from JSON
        List<String> cookieSelectors = LocatorReader.getLocators("cookies", "acceptButton");
        
        WebElement cookieButton = null;
        for (String selector : cookieSelectors) {
            try {
                cookieButton = getWait().until(ExpectedConditions.elementToBeClickable(By.xpath(selector)));
                if (cookieButton != null && cookieButton.isDisplayed()) {
                    TestLogger.info("Cookie consent button found, clicking...");
                    cookieButton.click();
                    TestLogger.info("Cookies accepted");
                    TestReporter.reportStepSuccess("Accept Cookies", "Cookies accepted successfully");
                    // Wait for banner to disappear
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return;
                }
            } catch (Exception e) {
                // Continue to next selector
            }
        }
        
        // If no cookie button found, it's okay - cookies might not be present
        TestLogger.debug("No cookie consent banner found - proceeding");
        TestReporter.reportStepWarning("Accept Cookies", "No cookie consent banner found");
    }
}
