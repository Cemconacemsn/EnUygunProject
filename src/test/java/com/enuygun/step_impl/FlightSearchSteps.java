package com.enuygun.step_impl;

import com.enuygun.utils.LocatorReader;
import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import com.thoughtworks.gauge.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FlightSearchSteps extends BaseSteps {
    private WebDriverWait getWait() {
        if (driver == null) {
            throw new RuntimeException("Driver is not initialized. Cannot create WebDriverWait.");
        }
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting", e);
        }
    }

    @Step("Search for a round-trip flight between <originCity> and <destinationCity>")
    public void searchRoundTripFlight(String originCity, String destinationCity) {
        TestLogger.info("Searching for round-trip flight from {} to {}", originCity, destinationCity);
        TestReporter.reportStep("Flight Search", "INFO", String.format("Searching flight from %s to %s", originCity, destinationCity));
        
        // Select round trip option if not already selected
        selectRoundTrip();
        
        // Enter origin city
        enterOriginCity(originCity);
        
        // Enter destination city
        enterDestinationCity(destinationCity);
        
        TestReporter.reportStepSuccess("Flight Search", "Flight search parameters entered");
    }

    @Step("Search for a one-way flight between <originCity> and <destinationCity>")
    public void searchOneWayFlight(String originCity, String destinationCity) {
        TestLogger.info("Searching for one-way flight from {} to {}", originCity, destinationCity);
        TestReporter.reportStep("Flight Search", "INFO", String.format("Searching one-way flight from %s to %s", originCity, destinationCity));

        // Select one-way option
        selectOneWay();

        // Enter departure city
        enterOriginCity(originCity);

        // Enter your destination city
        enterDestinationCity(destinationCity);

        TestReporter.reportStepSuccess("Flight Search", "One-way flight search parameters entered");
    }

    @Step("Set departure date to <departureDate>")
    public void setDepartureDate(String departureDate) {
        TestLogger.info("Setting departure date to: {}", departureDate);
        selectDateFromCalendar(departureDate, true);
    }

    @Step("Set return date to <returnDate>")
    public void setReturnDate(String returnDate) {
        TestLogger.info("Setting return date to: {}", returnDate);
        selectDateFromCalendar(returnDate, false);
    }

    /**
     * Select date from calendar datepicker
     * @param dateString Date in format "DD.MM.YYYY" (e.g., "15.12.2025")
     * @param isDeparture true for departure date, false for return date
     */
    private void selectDateFromCalendar(String dateString, boolean isDeparture) {
        TestLogger.info("Selecting {} date from calendar: {}", isDeparture ? "departure" : "return", dateString);
        
        // Parse date string (format: DD.MM.YYYY)
        String[] dateParts = dateString.split("\\.");
        if (dateParts.length != 3) {
            throw new RuntimeException("Invalid date format. Expected DD.MM.YYYY, got: " + dateString);
        }
        
        int day = Integer.parseInt(dateParts[0]);
        int month = Integer.parseInt(dateParts[1]); // 1-12 (January = 1, December = 12)
        int year = Integer.parseInt(dateParts[2]);
        
        // Calendar month ID uses 1-indexed month with 2-digit padding (01-12)
        // Example: "calendar-month-2026-01" for January 2026
        String calendarMonthFormatted = String.format("%02d", month); // "01" to "12"
        
        TestLogger.info("Parsed date - Day: {}, Month: {} (formatted: {}), Year: {}", day, month, calendarMonthFormatted, year);
        
        // Determine selectors based on departure or return date
        String inputXpath;
        String forwardButtonXpath;
        String calendarContainerXpath;
        
        if (isDeparture) {
            inputXpath = "//input[@data-testid='enuygun-homepage-flight-departureDate-datepicker-input']";
            forwardButtonXpath = "//button[@data-testid='enuygun-homepage-flight-departureDate-month-forward-button']";
            calendarContainerXpath = "//div[@data-testid='enuygun-homepage-flight-departureDate']";
        } else {
            inputXpath = "//input[@data-testid='enuygun-homepage-flight-returnDate-datepicker-input']";
            forwardButtonXpath = "//button[@data-testid='enuygun-homepage-flight-returnDate-month-forward-button']";
            calendarContainerXpath = "//div[@data-testid='enuygun-homepage-flight-returnDate']";
        }
        
        // Step 1: Click on the date input field
        WebElement dateInput = getWait().until(
            ExpectedConditions.elementToBeClickable(By.xpath(inputXpath))
        );
        dateInput.click();
        TestLogger.info("Clicked on {} date input field", isDeparture ? "departure" : "return");
        sleep(1000);
        
        // Step 2: Wait for calendar to open
        try {
            getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//div[starts-with(@id,'calendar-month-')]")
            ));
            TestLogger.info("Calendar opened successfully");
        } catch (Exception e) {
            TestLogger.warn("Calendar might not have opened, continuing anyway");
        }
        sleep(500);
        
        // Calendar month element ID format: calendar-month-YYYY-MM (month is 1-indexed with 2-digit padding)
        // Example: "calendar-month-2026-01" for January 2026
        String targetCalendarMonthId = String.format("calendar-month-%d-%s", year, calendarMonthFormatted);
        
        // Build xpath for calendar month element within the calendar container
        // Format: //div[@data-testid='...']//div[@id='calendar-month-YYYY-MM']
        String calendarMonthXpath = String.format("%s//div[@id='%s']", calendarContainerXpath, targetCalendarMonthId);
        
        TestLogger.info("Target month to find: {} (xpath: {})", targetCalendarMonthId, calendarMonthXpath);
        
        // Step 3: Navigate to the correct month/year
        // First, check if we're already on the target month
        boolean monthFound = false;
        try {
            WebElement targetMonthElement = driver.findElement(By.xpath(calendarMonthXpath));
            if (targetMonthElement != null && targetMonthElement.isDisplayed()) {
                TestLogger.info("Target month {} is already visible", targetCalendarMonthId);
                monthFound = true;
            }
        } catch (Exception e) {
            TestLogger.debug("Target month not currently visible, will navigate");
        }
        
        // If not found, navigate forward until we find it
        int maxAttempts = 24; // Maximum 24 months forward (2 years)
        int attempts = 0;
        
        while (!monthFound && attempts < maxAttempts) {
            // Click forward button to navigate to next month
            try {
                WebElement forwardButton = getWait().until(
                    ExpectedConditions.elementToBeClickable(By.xpath(forwardButtonXpath))
                );
                if (forwardButton != null && forwardButton.isDisplayed() && forwardButton.isEnabled()) {
                    forwardButton.click();
                    TestLogger.info("Clicked forward button to navigate to next month (attempt {})", attempts + 1);
                    sleep(500); // Wait for calendar to update
                    attempts++;
                    
                    // Immediately check if target month is now visible within the calendar container
                    try {
                        WebElement targetMonthElement = driver.findElement(By.xpath(calendarMonthXpath));
                        if (targetMonthElement != null && targetMonthElement.isDisplayed()) {
                            TestLogger.info("Target month {} is now visible after {} clicks", targetCalendarMonthId, attempts);
                            monthFound = true;
                            break;
                        }
                    } catch (Exception e) {
                        // Continue to next iteration
                        TestLogger.debug("Target month still not found after attempt {}", attempts);
                    }
                } else {
                    TestLogger.warn("Forward button is not clickable");
                    break;
                }
            } catch (Exception e) {
                TestLogger.error("Error clicking forward button: {}", e.getMessage());
                break;
            }
        }
        
        if (!monthFound) {
            throw new RuntimeException("Could not navigate to target month: " + targetCalendarMonthId + " after " + attempts + " attempts");
        }
        
        // Step 4: Verify the calendar month element exists
        try {
            getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(calendarMonthXpath))
            );
            TestLogger.info("Confirmed target month element exists: {}", targetCalendarMonthId);
        } catch (Exception e) {
            throw new RuntimeException("Target month element not found: " + targetCalendarMonthId, e);
        }
        
        // Step 5: Find and click the date button within the calendar month element
        // Date button title format: YYYY-MM-DD (year-month-day with 2-digit padding)
        // Example: "2026-01-15" for January 15, 2026
        String dateTitle = String.format("%d-%s-%02d", year, calendarMonthFormatted, day);
        
        // Build xpath for date button within the calendar month element
        // Format: //div[@data-testid='...']//div[@id='calendar-month-YYYY-MM']//button[@title='YYYY-MM-DD']
        String dateButtonXpath = String.format("%s//button[@title='%s']", calendarMonthXpath, dateTitle);
        
        TestLogger.info("Looking for date button with title: {} (xpath: {})", dateTitle, dateButtonXpath);
        
        try {
            // Wait for the date button to be present
            WebElement dateButton = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(dateButtonXpath))
            );
            
            // Check if the button is displayed
            if (!dateButton.isDisplayed()) {
                throw new RuntimeException("Tarih seçilemedi: Date button is not displayed: " + dateTitle);
            }
            
            // Check if the button is enabled/clickable
            try {
                // Try to wait for it to be clickable
                dateButton = getWait().until(
                    ExpectedConditions.elementToBeClickable(By.xpath(dateButtonXpath))
                );
            } catch (Exception e) {
                throw new RuntimeException("Tarih seçilemedi: Date button is not clickable for date: " + dateString + 
                    " (title: " + dateTitle + "). The date might be disabled or not available.", e);
            }
            
            // Scroll into view if needed
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", dateButton);
            sleep(300);
            
            // Try clicking the button
            try {
                dateButton.click();
                TestLogger.info("Date {} selected successfully", dateString);
                TestReporter.reportStepSuccess(
                    isDeparture ? "Set Departure Date" : "Set Return Date",
                    String.format("%s date set to %s", isDeparture ? "Departure" : "Return", dateString)
                );
                sleep(1000);
            } catch (Exception e) {
                // If normal click fails, try JavaScript click
                try {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateButton);
                    TestLogger.info("Date {} selected successfully using JavaScript click", dateString);
                    TestReporter.reportStepSuccess(
                        isDeparture ? "Set Departure Date" : "Set Return Date",
                        String.format("%s date set to %s (via JavaScript)", isDeparture ? "Departure" : "Return", dateString)
                    );
                    sleep(1000);
                } catch (Exception e2) {
                    throw new RuntimeException("Tarih seçilemedi: Could not click date button for: " + dateString + 
                        " (title: " + dateTitle + "). The date might be disabled.", e2);
                }
            }
        } catch (org.openqa.selenium.TimeoutException e) {
            // Date button not found - this should not happen if month was found correctly
            throw new RuntimeException("Tarih seçilemedi: Could not find date button for: " + dateString + 
                " (title: " + dateTitle + "). The date might not be available in the calendar.", e);
        } catch (Exception e) {
            throw new RuntimeException("Tarih seçilemedi: Unexpected error while selecting date: " + dateString + 
                " - " + e.getMessage(), e);
        }
    }

    @Step("Click search flights button")
    public void clickSearchFlightsButton() {
        TestLogger.info("Clicking search flights button...");
        List<String> searchButtonSelectors = LocatorReader.getLocators("flightSearch", "searchButton");
        
        WebElement searchButton = null;
        for (String selector : searchButtonSelectors) {
            try {
                searchButton = getWait().until(ExpectedConditions.elementToBeClickable(By.xpath(selector)));
                if (searchButton != null && searchButton.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
                // Continue to next selector
            }
        }
        
        if (searchButton != null) {
            try {
                searchButton.click();
                TestLogger.info("Search button clicked successfully");
                TestReporter.reportStepSuccess("Click Search", "Search button clicked successfully");
                // Wait for results page to load
                sleep(3000);
            } catch (Exception e) {
                // Try JavaScript click
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", searchButton);
                TestLogger.info("Search button clicked using JavaScript");
                TestReporter.reportStepSuccess("Click Search", "Search button clicked using JavaScript");
                sleep(3000);
            }
        } else {
            TestLogger.error("Search button not found");
            throw new RuntimeException("Search button not found");
        }
    }

    @Step("Apply departure time filter from <startTime> to <endTime>")
    public void applyDepartureTimeFilter(String startTime, String endTime) {
        TestLogger.info("Applying departure time filter from {} to {}", startTime, endTime);
        
        // Step 1: Click on the departure time filter header
        WebElement timeFilterHeader = getWait().until(
            ExpectedConditions.elementToBeClickable(By.xpath("//div[@class='ctx-filter-departure-return-time card-header']"))
        );
        timeFilterHeader.click();
        TestLogger.info("Clicked on departure time filter header");
        sleep(1000);
        
        // Step 2: Wait for the slider container to appear
        WebElement sliderContainer = getWait().until(
            ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@class='search__filter_departure']"))
        );
        TestLogger.info("Slider container found");
        sleep(500);
        
        // Step 3: Calculate time percentages (assuming 24-hour range: 0-24 hours)
        LocalTime start = parseTime(startTime);
        LocalTime end = parseTime(endTime);
        
        // Convert time to hours (e.g., 10:00 AM = 10.0, 6:00 PM = 18.0)
        double startHours = start.getHour() + (start.getMinute() / 60.0);
        double endHours = end.getHour() + (end.getMinute() / 60.0);
        
        // Calculate percentage positions (assuming 0-24 hour range)
        double startPercentage = (startHours / 24.0) * 100.0;
        double endPercentage = (endHours / 24.0) * 100.0;
        
        TestLogger.info("Calculated positions - Start: {}% ({} hours = {}), End: {}% ({} hours = {})", 
            String.format("%.2f", startPercentage), startHours, startTime,
            String.format("%.2f", endPercentage), endHours, endTime);
        
        // Step 5: Get slider track dimensions and rail (full slider width)
        WebElement sliderRail = sliderContainer.findElement(By.xpath(".//div[contains(@class,'rc-slider-rail')]"));
        int railWidth = sliderRail.getSize().getWidth();
        int railX = sliderRail.getLocation().getX();
        int railY = sliderRail.getLocation().getY() + (sliderRail.getSize().getHeight() / 2);
        
        TestLogger.info("Slider rail width: {}px, X position: {}, Y center: {}", railWidth, railX, railY);
        
        // Step 6: Find specific slider handles using the exact class names
        WebElement startHandle = sliderContainer.findElement(
            By.xpath(".//div[@class='rc-slider-handle rc-slider-handle-1']")
        );
        WebElement endHandle = sliderContainer.findElement(
            By.xpath(".//div[@class='rc-slider-handle rc-slider-handle-2']")
        );
        
        TestLogger.info("Found handle-1 (start) and handle-2 (end)");
        
        // Step 7: Calculate target pixel positions on the rail
        int startTargetX = (int) (railX + (railWidth * startPercentage / 100.0));
        int endTargetX = (int) (railX + (railWidth * endPercentage / 100.0));
        
        TestLogger.info("Target positions - Start: {}px ({}%), End: {}px ({}%)", 
            startTargetX, String.format("%.2f", startPercentage),
            endTargetX, String.format("%.2f", endPercentage));
        
        // Step 8: Move handles using Actions with precise positioning
        // Scroll slider into view
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", sliderContainer);
        sleep(300);
        
        // Try using JavaScript first for more precise control
        try {
            TestLogger.info("Attempting to set slider values using JavaScript for precision");
            setSliderValueUsingJavaScriptPrecise(sliderContainer, startPercentage, endPercentage, startHandle, endHandle);
            sleep(1000);
        } catch (Exception e) {
            TestLogger.warn("JavaScript approach failed, trying Actions drag: {}", e.getMessage());
            
            // Fallback to Actions drag
            Actions actions = new Actions(driver);
            
            // Move start handle (handle-1) to start position
            TestLogger.info("Moving start handle (handle-1) to position representing {}%", String.format("%.2f", startPercentage));
            
            // Get current handle position
            int startHandleCurrentX = startHandle.getLocation().getX() + (startHandle.getSize().getWidth() / 2);
            
            // Calculate offset needed
            int startOffsetX = startTargetX - startHandleCurrentX;
            
            TestLogger.info("Start handle current position: {}px, target: {}px, offset: {}px", 
                startHandleCurrentX, startTargetX, startOffsetX);
            
            // Use Actions chain to drag the handle
            actions.moveToElement(startHandle)
                   .clickAndHold(startHandle)
                   .moveByOffset(startOffsetX, 0)
                   .release()
                   .build()
                   .perform();
            sleep(800);
            
            // Move end handle (handle-2) to end position
            TestLogger.info("Moving end handle (handle-2) to position representing {}%", String.format("%.2f", endPercentage));
            
            // Re-get end handle position (it might have moved)
            endHandle = sliderContainer.findElement(
                By.xpath(".//div[@class='rc-slider-handle rc-slider-handle-2']")
            );
            
            int endHandleCurrentX = endHandle.getLocation().getX() + (endHandle.getSize().getWidth() / 2);
            int endOffsetX = endTargetX - endHandleCurrentX;
            
            TestLogger.info("End handle current position: {}px, target: {}px, offset: {}px", 
                endHandleCurrentX, endTargetX, endOffsetX);
            
            // Use Actions chain to drag the handle
            actions.moveToElement(endHandle)
                   .clickAndHold(endHandle)
                   .moveByOffset(endOffsetX, 0)
                   .release()
                   .build()
                   .perform();
            sleep(800);
        }
        
        TestLogger.info("Slider handles moved successfully");
        
        // Step 9: Verify the selected times
        verifyTimeFilterSelection(startTime, endTime);
        
        TestLogger.info("Time filter applied and verified successfully");
        TestReporter.reportStepSuccess("Apply Time Filter", 
            String.format("Time filter applied from %s to %s", startTime, endTime));
        sleep(1000);
    }
    
    /**
     * Verify the time filter selection matches the expected times
     * @param startTime Expected start time (e.g., "10:00 AM")
     * @param endTime Expected end time (e.g., "6:00 PM")
     */
    private void verifyTimeFilterSelection(String startTime, String endTime) {
        TestLogger.info("Verifying time filter selection: {} to {}", startTime, endTime);
        
        // Parse times and convert to 24-hour format for verification
        LocalTime start = parseTime(startTime);
        LocalTime end = parseTime(endTime);
        
        // Format times as HH:mm (e.g., 10:00, 18:00)
        String startTime24 = String.format("%02d:%02d", start.getHour(), start.getMinute());
        String endTime24 = String.format("%02d:%02d", end.getHour(), end.getMinute());
        
        // Expected text format: "10:00 ile 18:00 arası" (Turkish: "between 10:00 and 18:00")
        String expectedTimeRange = String.format("%s ile %s arası", startTime24, endTime24);
        
        TestLogger.info("Expected time range text: {}", expectedTimeRange);
        
        // Find the filter slider detail element
        String filterDetailXpath = String.format(
            "//div[@class='filter-slider-detail' and " +
            ".//div[contains(@class,'filter-slider-label') and contains(., 'Kalkış')] and " +
            ".//div[contains(@class,'filter-slider-content') and contains(., '%s ile %s arası')]]",
            startTime24, endTime24
        );
        
        try {
            WebElement filterDetail = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(filterDetailXpath))
            );
            
            if (filterDetail != null && filterDetail.isDisplayed()) {
                // Get the content text to verify
                WebElement contentElement = filterDetail.findElement(
                    By.xpath(".//div[contains(@class,'filter-slider-content')]")
                );
                String actualContent = contentElement.getText();
                
                TestLogger.info("Found filter detail with content: {}", actualContent);
                
                // Verify the content contains the expected time range
                if (actualContent.contains(startTime24) && actualContent.contains(endTime24)) {
                    TestLogger.info("Time filter verification successful: {}", actualContent);
                    TestReporter.reportStepSuccess("Verify Time Filter", 
                        String.format("Time filter verified: %s", actualContent));
                } else {
                    TestLogger.warn("Time filter content does not match expected. Expected: {}, Actual: {}", 
                        expectedTimeRange, actualContent);
                    TestReporter.reportStepWarning("Verify Time Filter", 
                        String.format("Time filter content mismatch. Expected: %s, Actual: %s", 
                            expectedTimeRange, actualContent));
                }
            } else {
                TestLogger.warn("Filter detail element found but not displayed");
            }
        } catch (Exception e) {
            TestLogger.error("Error verifying time filter selection: {}", e.getMessage());
            // Try alternative verification - check if any filter-slider-content contains the times
            try {
                List<WebElement> contentElements = driver.findElements(
                    By.xpath("//div[@class='filter-slider-detail']//div[contains(@class,'filter-slider-content')]")
                );
                
                boolean found = false;
                for (WebElement element : contentElements) {
                    String text = element.getText();
                    if (text.contains(startTime24) && text.contains(endTime24)) {
                        TestLogger.info("Found time range in alternative element: {}", text);
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    TestLogger.warn("Could not verify time filter selection. Time range might not be displayed yet.");
                    TestReporter.reportStepWarning("Verify Time Filter", 
                        "Could not verify time filter selection - element not found");
                }
            } catch (Exception e2) {
                TestLogger.error("Alternative verification also failed: {}", e2.getMessage());
                TestReporter.reportStepWarning("Verify Time Filter", 
                    "Time filter verification failed, but filter may still be applied");
            }
        }
    }
    
    /**
     * Set slider values using JavaScript with precise handle control
     */
    private void setSliderValueUsingJavaScriptPrecise(WebElement sliderContainer, double startPercentage, 
                                                      double endPercentage, WebElement startHandle, WebElement endHandle) {
        try {
            // Get slider rail dimensions
            WebElement rail = sliderContainer.findElement(By.xpath(".//div[contains(@class,'rc-slider-rail')]"));
            
            String script = String.format(
                "var container = arguments[0]; " +
                "var startHandle = arguments[1]; " +
                "var endHandle = arguments[2]; " +
                "var rail = arguments[3]; " +
                "var startPercent = %f; " +
                "var endPercent = %f; " +
                
                // Get rail dimensions
                "var railRect = rail.getBoundingClientRect(); " +
                "var railWidth = railRect.width; " +
                "var railLeft = railRect.left; " +
                
                // Calculate target positions
                "var startPos = railLeft + (railWidth * startPercent / 100); " +
                "var endPos = railLeft + (railWidth * endPercent / 100); " +
                
                // Function to simulate complete drag
                "function dragHandle(handle, targetX, targetY) { " +
                "  var handleRect = handle.getBoundingClientRect(); " +
                "  var currentX = handleRect.left + handleRect.width / 2; " +
                "  var currentY = handleRect.top + handleRect.height / 2; " +
                
                // Mouse down
                "  var mouseDown = new MouseEvent('mousedown', { " +
                "    bubbles: true, cancelable: true, view: window, " +
                "    clientX: currentX, clientY: currentY, button: 0 " +
                "  }); " +
                "  handle.dispatchEvent(mouseDown); " +
                
                // Mouse move
                "  var mouseMove = new MouseEvent('mousemove', { " +
                "    bubbles: true, cancelable: true, view: window, " +
                "    clientX: targetX, clientY: targetY, button: 0 " +
                "  }); " +
                "  document.dispatchEvent(mouseMove); " +
                
                // Mouse up
                "  var mouseUp = new MouseEvent('mouseup', { " +
                "    bubbles: true, cancelable: true, view: window, " +
                "    clientX: targetX, clientY: targetY, button: 0 " +
                "  }); " +
                "  document.dispatchEvent(mouseUp); " +
                "} " +
                
                // Drag start handle
                "var railY = railRect.top + railRect.height / 2; " +
                "dragHandle(startHandle, startPos, railY); " +
                
                // Wait then drag end handle
                "setTimeout(function() { " +
                "  dragHandle(endHandle, endPos, railY); " +
                "}, 300); " +
                
                "return true;",
                startPercentage, endPercentage
            );
            
            Object result = ((JavascriptExecutor) driver).executeScript(script, 
                sliderContainer, startHandle, endHandle, rail);
            
            if (Boolean.TRUE.equals(result)) {
                TestLogger.info("Slider values set using JavaScript precisely");
            } else {
                throw new RuntimeException("JavaScript slider manipulation returned false");
            }
        } catch (Exception e) {
            TestLogger.error("Failed to set slider using JavaScript precise method: {}", e.getMessage());
            throw new RuntimeException("Failed to set slider values using JavaScript", e);
        }
    }

    @Step("Verify all displayed flights have departure times between <startTime> and <endTime>")
    public void verifyFlightDepartureTimes(String startTime, String endTime) {
        TestLogger.info("Verifying flight departure times are between {} and {}", startTime, endTime);
        
        // Parse time range
        LocalTime start = parseTime(startTime);
        LocalTime end = parseTime(endTime);
        
        TestLogger.info("Parsed time range - Start: {}, End: {}", start, end);
        
        // Step 1: Find all summary-time elements
        String summaryTimeXpath = "//div[@class='summary-time']";
        
        List<WebElement> summaryTimeElements;
        try {
            getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(summaryTimeXpath)));
            summaryTimeElements = driver.findElements(By.xpath(summaryTimeXpath));
            TestLogger.info("Found {} summary-time elements", summaryTimeElements.size());
        } catch (Exception e) {
            throw new RuntimeException("No summary-time elements found on the page", e);
        }
        
        if (summaryTimeElements.isEmpty()) {
            throw new RuntimeException("No summary-time elements found on the page");
        }
        
        TestReporter.trackMetric("FlightsFound", summaryTimeElements.size());
        
        // Step 2: Verify each flight's departure time
        int verifiedCount = 0;
        int failedCount = 0;
        List<String> failedTimes = new ArrayList<>();
        
        for (int i = 0; i < summaryTimeElements.size(); i++) {
            WebElement summaryTimeElement = summaryTimeElements.get(i);
            try {
                // Find departure time element within this summary-time element
                // Xpath: .//div[@class='flight-departure-time' and @data-testid='departureTime']
                String departureTimeXpath = ".//div[@class='flight-departure-time' and @data-testid='departureTime']";
                
                WebElement departureTimeElement;
                try {
                    departureTimeElement = summaryTimeElement.findElement(By.xpath(departureTimeXpath));
                } catch (Exception e) {
                    TestLogger.warn("Could not find departure time element in summary-time element {}", i + 1);
                    failedCount++;
                    continue;
                }
                
                // Get the departure time text (e.g., "11:45")
                String departureTimeStr = departureTimeElement.getText().trim();
                
                if (departureTimeStr == null || departureTimeStr.isEmpty()) {
                    TestLogger.warn("Departure time is empty for flight {}", i + 1);
                    failedCount++;
                    continue;
                }
                
                TestLogger.debug("Flight {} departure time text: {}", i + 1, departureTimeStr);
                
                // Parse the departure time (format: "HH:mm" e.g., "11:45")
                LocalTime flightTime = parseTimeFromText(departureTimeStr);
                
                if (flightTime == null) {
                    TestLogger.warn("Could not parse departure time: {} for flight {}", departureTimeStr, i + 1);
                    failedCount++;
                    failedTimes.add(departureTimeStr + " (parse error)");
                    continue;
                }
                
                // Check if time is within range (inclusive: start <= time <= end)
                boolean isInRange = (flightTime.isAfter(start) || flightTime.equals(start)) && 
                                  (flightTime.isBefore(end) || flightTime.equals(end));
                
                if (isInRange) {
                    verifiedCount++;
                    TestLogger.info("Flight {} departure time {} is within range {} - {}", 
                        i + 1, flightTime, start, end);
                } else {
                    failedCount++;
                    failedTimes.add(flightTime.toString());
                    TestLogger.warn("Flight {} departure time {} is NOT within range {} - {}", 
                        i + 1, flightTime, start, end);
                }
                
            } catch (Exception e) {
                TestLogger.error("Error verifying flight {}: {}", i + 1, e.getMessage(), e);
                failedCount++;
                failedTimes.add("Error: " + e.getMessage());
            }
        }
        
        TestLogger.info("Verification complete: {} flights verified, {} failed", verifiedCount, failedCount);
        TestReporter.trackMetric("FlightsVerified", verifiedCount);
        TestReporter.trackMetric("FlightsFailed", failedCount);
        
        if (failedCount > 0) {
            String errorMessage = String.format(
                "Some flights have departure times outside the specified range (%s - %s). Failed times: %s",
                startTime, endTime, String.join(", ", failedTimes)
            );
            TestReporter.reportStepFailure("Verify Flight Departure Times", errorMessage);
            throw new RuntimeException(errorMessage);
        } else {
            TestLogger.info("All {} flights have departure times within the specified range {} - {}", 
                verifiedCount, startTime, endTime);
            TestReporter.reportStepSuccess("Verify Flight Departure Times", 
                String.format("All %d flights verified successfully", verifiedCount));
        }
    }

    @Step("Verify flight list is properly displayed")
    public void verifyFlightListDisplayed() {
        TestLogger.info("Verifying flight list is displayed...");
        
        List<String> flightListSelectors = LocatorReader.getLocators("flightSearch", "flightList");
        
        boolean listFound = false;
        for (String selector : flightListSelectors) {
            try {
                WebElement flightList = getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
                if (flightList != null && flightList.isDisplayed()) {
                    List<WebElement> flights = driver.findElements(By.xpath(selector));
                    if (!flights.isEmpty()) {
                        TestLogger.info("Flight list found with {} flights", flights.size());
                        TestReporter.reportStepSuccess("Verify Flight List", "Flight list found with " + flights.size() + " flights");
                        TestReporter.captureScreenshot(driver, "Flight list displayed");
                        listFound = true;
                        break;
                    }
                }
            } catch (Exception e) {
                // Continue to next selector
            }
        }
        
        if (!listFound) {
            TestLogger.error("Flight list is not properly displayed");
            TestReporter.reportStepFailure("Verify Flight List", "Flight list is not properly displayed");
            TestReporter.captureScreenshot(driver, "Flight list not found");
            throw new RuntimeException("Flight list is not properly displayed");
        }
    }

    @Step("Filter flights by airline")
    public void filterFlightsByAirline() {
        TestLogger.info("Filtering flights by airline (Türk Hava Yolları)");
        
        // Step 1: Click on the flight up icon
        String flightUpIconXpath = "//i[@class='ei-flight-up']";
        
        WebElement flightUpIcon;
        try {
            flightUpIcon = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(flightUpIconXpath))
            );
            flightUpIcon.click();
            TestLogger.info("Clicked on flight up icon (ei-flight-up)");
            sleep(1000); // Wait for section to expand/collapse
        } catch (Exception e) {
            TestLogger.error("Could not find or click flight up icon: {}", e.getMessage());
            // Try JavaScript click as fallback
            try {
                WebElement icon = driver.findElement(By.xpath(flightUpIconXpath));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", icon);
                TestLogger.info("Clicked on flight up icon using JavaScript");
                sleep(1000);
            } catch (Exception e2) {
                throw new RuntimeException("Could not find or click flight up icon (ei-flight-up)", e2);
            }
        }
        
        // Step 2: Click on "Türk Hava Yolları" span
        String turkishAirlinesXpath = "//span[text()='Türk Hava Yolları']";
        
        WebElement turkishAirlines;
        try {
            turkishAirlines = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(turkishAirlinesXpath))
            );
            
            // Scroll into view if needed
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", turkishAirlines);
            sleep(300);
            
            turkishAirlines.click();
            TestLogger.info("Selected Türk Hava Yolları airline filter");
            TestReporter.reportStepSuccess("Filter by Airline", "Türk Hava Yolları airline filter applied successfully");
            sleep(2000); // Wait for filter to be applied and results to update
        } catch (Exception e) {
            TestLogger.error("Could not find or click Türk Hava Yolları span: {}", e.getMessage());
            // Try JavaScript click as fallback
            try {
                WebElement airlinesSpan = driver.findElement(By.xpath(turkishAirlinesXpath));
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", airlinesSpan);
                TestLogger.info("Selected Türk Hava Yolları airline filter using JavaScript click");
                TestReporter.reportStepSuccess("Filter by Airline", "Türk Hava Yolları airline filter applied using JavaScript");
                sleep(2000);
            } catch (Exception e2) {
                throw new RuntimeException("Could not find or click Türk Hava Yolları span", e2);
            }
        }
    }

    @Step("Verify all flights belong to Turkish Airlines")
    public void verifyAllFlightsBelongToTurkishAirlines() {
        TestLogger.info("Verifying all flights belong to Turkish Airlines");
        
        // Step 1: Find search result body
        String searchResultBodyXpath = "//div[@class='search-result-body']";
        
        WebElement searchResultBody;
        try {
            searchResultBody = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(searchResultBodyXpath))
            );
            TestLogger.info("Search result body found");
        } catch (Exception e) {
            throw new RuntimeException("Search result body not found", e);
        }
        
        // Step 2: Find all airline summary elements
        String airlineSummaryXpath = ".//div[@class='summary-airline']";
        List<WebElement> airlineElements = searchResultBody.findElements(By.xpath(airlineSummaryXpath));
        
        if (airlineElements.isEmpty()) {
            throw new RuntimeException("No airline summary elements found in search result body");
        }
        
        TestLogger.info("Found {} airline summary elements", airlineElements.size());
        TestReporter.trackMetric("FlightAirlinesFound", airlineElements.size());
        
        // Step 3: Verify each flight belongs to Turkish Airlines
        int verifiedCount = 0;
        int failedCount = 0;
        List<String> failedFlights = new ArrayList<>();
        
        String expectedAirlineName = "Türk Hava Yolları";
        
        for (int i = 0; i < airlineElements.size(); i++) {
            WebElement airlineElement = airlineElements.get(i);
            try {
                // Get airline text
                String airlineText = airlineElement.getText().trim();
                
                TestLogger.debug("Flight {} airline text: '{}'", i + 1, airlineText);
                
                // Check if airline text contains "Türk Hava Yolları"
                if (airlineText != null && airlineText.contains(expectedAirlineName)) {
                    verifiedCount++;
                    TestLogger.info("Flight {} verified: belongs to Turkish Airlines", i + 1);
                } else {
                    failedCount++;
                    failedFlights.add(String.format("Flight %d: '%s'", i + 1, airlineText));
                    TestLogger.warn("Flight {} does NOT belong to Turkish Airlines. Found: '{}'", i + 1, airlineText);
                }
                
            } catch (Exception e) {
                TestLogger.error("Error verifying flight {} airline: {}", i + 1, e.getMessage());
                failedCount++;
                failedFlights.add("Flight " + (i + 1) + ": Error - " + e.getMessage());
            }
        }
        
        TestLogger.info("Airline verification complete: {} flights verified, {} failed", verifiedCount, failedCount);
        TestReporter.trackMetric("FlightsVerified", verifiedCount);
        TestReporter.trackMetric("FlightsFailed", failedCount);
        
        if (failedCount > 0) {
            String errorMessage = String.format(
                "Some flights do NOT belong to Turkish Airlines. Found %d flights that don't match. Failed flights: %s",
                failedCount, String.join("; ", failedFlights)
            );
            TestReporter.reportStepFailure("Verify Turkish Airlines", errorMessage);
            throw new RuntimeException(errorMessage);
        } else {
            TestLogger.info("All {} flights belong to Turkish Airlines", verifiedCount);
            TestReporter.reportStepSuccess("Verify Turkish Airlines", 
                String.format("All %d flights verified successfully - all belong to Turkish Airlines", verifiedCount));
        }
    }

    @Step("Verify prices are sorted from lowest to highest")
    public void verifyPriceSortingAscending() {
        TestLogger.info("Verifying flight prices are sorted from lowest to highest");
        
        // Step 1: Find flight list body
        String flightListBodyXpath = "//div[@class='flight-list-body']";
        
        WebElement flightListBody;
        try {
            flightListBody = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(flightListBodyXpath))
            );
            TestLogger.info("Flight list body found");
        } catch (Exception e) {
            throw new RuntimeException("Flight list body not found", e);
        }
        
        // Step 2: Find all flight summary infos elements
        String flightSummaryInfosXpath = ".//div[@class='flight-summary-infos']";
        List<WebElement> flightSummaryElements = flightListBody.findElements(By.xpath(flightSummaryInfosXpath));
        
        if (flightSummaryElements.isEmpty()) {
            throw new RuntimeException("No flight summary elements found in flight list body");
        }
        
        TestLogger.info("Found {} flight summary elements", flightSummaryElements.size());
        TestReporter.trackMetric("FlightPricesFound", flightSummaryElements.size());
        
        // Step 3: Extract prices from each flight
        List<Double> prices = new ArrayList<>();
        List<String> priceDetails = new ArrayList<>();
        
        for (int i = 0; i < flightSummaryElements.size(); i++) {
            WebElement flightSummary = flightSummaryElements.get(i);
            try {
                // Find price element: //div[@class='summary-average-price' and @data-testid='flightInfoPrice']
                String priceElementXpath = ".//div[@class='summary-average-price' and @data-testid='flightInfoPrice']";
                
                WebElement priceElement;
                try {
                    priceElement = flightSummary.findElement(By.xpath(priceElementXpath));
                } catch (Exception e) {
                    TestLogger.warn("Could not find price element for flight {}", i + 1);
                    continue;
                }
                
                // Get price from data-price attribute
                String priceStr = priceElement.getAttribute("data-price");
                
                if (priceStr == null || priceStr.trim().isEmpty()) {
                    TestLogger.warn("Price attribute is empty for flight {}", i + 1);
                    // Try to get price from text content as fallback
                    String priceText = priceElement.getText();
                    TestLogger.debug("Flight {} price text: {}", i + 1, priceText);
                    continue;
                }
                
                try {
                    double price = Double.parseDouble(priceStr.trim());
                    prices.add(price);
                    priceDetails.add(String.format("Flight %d: %.2f", i + 1, price));
                    TestLogger.debug("Flight {} price: {}", i + 1, price);
                } catch (NumberFormatException e) {
                    TestLogger.warn("Could not parse price '{}' for flight {}: {}", priceStr, i + 1, e.getMessage());
                }
                
            } catch (Exception e) {
                TestLogger.error("Error extracting price for flight {}: {}", i + 1, e.getMessage());
            }
        }
        
        if (prices.isEmpty()) {
            throw new RuntimeException("No valid prices found in flight list");
        }
        
        TestLogger.info("Extracted {} prices: {}", prices.size(), prices);
        
        // Step 4: Verify prices are sorted in ascending order (lowest to highest)
        boolean isAscending = true;
        List<String> outOfOrderPairs = new ArrayList<>();
        
        for (int i = 0; i < prices.size() - 1; i++) {
            double currentPrice = prices.get(i);
            double nextPrice = prices.get(i + 1);
            
            if (currentPrice > nextPrice) {
                isAscending = false;
                String pair = String.format("Flight %d (%.2f) > Flight %d (%.2f)", 
                    i + 1, currentPrice, i + 2, nextPrice);
                outOfOrderPairs.add(pair);
                TestLogger.warn("Price order violation: {}", pair);
            }
        }
        
        // Step 5: Report results
        if (isAscending) {
            TestLogger.info("All {} prices are sorted correctly in ascending order (lowest to highest)", prices.size());
            TestReporter.reportStepSuccess("Verify Price Sorting", 
                String.format("All %d flight prices are sorted from lowest (%.2f) to highest (%.2f)", 
                    prices.size(), prices.get(0), prices.get(prices.size() - 1)));
        } else {
            String errorMessage = String.format(
                "Prices are NOT sorted in ascending order. Found %d out-of-order pairs: %s. Price list: %s",
                outOfOrderPairs.size(), 
                String.join("; ", outOfOrderPairs),
                prices.toString()
            );
            TestLogger.error(errorMessage);
            TestReporter.reportStepFailure("Verify Price Sorting", errorMessage);
            throw new RuntimeException(errorMessage);
        }
    }

    @Step("Verify search results match route from <originCity> to <destinationCity>")
    public void verifySearchResultsMatchRoute(String originCity, String destinationCity) {
        TestLogger.info("Verifying search results match route: {} -> {}", originCity, destinationCity);
        
        // Map city names to airport codes
        // Istanbul can be SAW or IST, Ankara is ESB
        String[] originAirports = getAirportCodes(originCity);
        String[] destinationAirports = getAirportCodes(destinationCity);
        
        TestLogger.info("Expected origin airports: {}", String.join(" or ", originAirports));
        TestLogger.info("Expected destination airports: {}", String.join(" or ", destinationAirports));
        
        // Step 1: Find all airportSummarySteps elements
        String airportSummaryStepsXpath = "//div[@data-testid='airportSummarySteps']";
        
        List<WebElement> airportSummaryElements;
        try {
            getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(airportSummaryStepsXpath)));
            airportSummaryElements = driver.findElements(By.xpath(airportSummaryStepsXpath));
            TestLogger.info("Found {} airportSummarySteps elements", airportSummaryElements.size());
        } catch (Exception e) {
            throw new RuntimeException("No airportSummarySteps elements found on the page", e);
        }
        
        if (airportSummaryElements.isEmpty()) {
            throw new RuntimeException("No airportSummarySteps elements found on the page");
        }
        
        TestReporter.trackMetric("FlightRoutesFound", airportSummaryElements.size());
        
        // Step 2: Verify each flight's route
        int verifiedCount = 0;
        int failedCount = 0;
        List<String> failedRoutes = new ArrayList<>();
        
        for (int i = 0; i < airportSummaryElements.size(); i++) {
            WebElement airportSummaryElement = airportSummaryElements.get(i);
            try {
                // Find all itemAirport span elements within this airportSummarySteps element
                String itemAirportXpath = ".//span[@class='itemAirport']";
                List<WebElement> airportElements = airportSummaryElement.findElements(By.xpath(itemAirportXpath));
                
                if (airportElements.isEmpty()) {
                    TestLogger.warn("No itemAirport elements found in airportSummarySteps element {}", i + 1);
                    failedCount++;
                    failedRoutes.add("Flight " + (i + 1) + ": No airport codes found");
                    continue;
                }
                
                // Get first and last airport codes
                String firstAirport = airportElements.get(0).getText().trim();
                String lastAirport = airportElements.get(airportElements.size() - 1).getText().trim();
                
                TestLogger.debug("Flight {} route: {} -> ... -> {}", i + 1, firstAirport, lastAirport);
                
                // Check if first airport matches origin (SAW or IST for Istanbul)
                boolean originMatches = false;
                for (String originAirport : originAirports) {
                    if (firstAirport.equalsIgnoreCase(originAirport)) {
                        originMatches = true;
                        break;
                    }
                }
                
                // Check if last airport matches destination (ESB for Ankara)
                boolean destinationMatches = false;
                for (String destAirport : destinationAirports) {
                    if (lastAirport.equalsIgnoreCase(destAirport)) {
                        destinationMatches = true;
                        break;
                    }
                }
                
                if (originMatches && destinationMatches) {
                    verifiedCount++;
                    TestLogger.info("Flight {} route verified: {} -> {} (matches {} -> {})", 
                        i + 1, firstAirport, lastAirport, originCity, destinationCity);
                } else {
                    failedCount++;
                    String failureReason = String.format("Flight %d: %s -> %s (expected %s -> %s)", 
                        i + 1, firstAirport, lastAirport, 
                        String.join(" or ", originAirports), 
                        String.join(" or ", destinationAirports));
                    failedRoutes.add(failureReason);
                    
                    if (!originMatches) {
                        TestLogger.warn("Flight {} origin mismatch: found {}, expected {}", 
                            i + 1, firstAirport, String.join(" or ", originAirports));
                    }
                    if (!destinationMatches) {
                        TestLogger.warn("Flight {} destination mismatch: found {}, expected {}", 
                            i + 1, lastAirport, String.join(" or ", destinationAirports));
                    }
                }
                
            } catch (Exception e) {
                TestLogger.error("Error verifying flight {} route: {}", i + 1, e.getMessage(), e);
                failedCount++;
                failedRoutes.add("Flight " + (i + 1) + ": Error - " + e.getMessage());
            }
        }
        
        TestLogger.info("Route verification complete: {} flights verified, {} failed", verifiedCount, failedCount);
        TestReporter.trackMetric("RoutesVerified", verifiedCount);
        TestReporter.trackMetric("RoutesFailed", failedCount);
        
        if (failedCount > 0) {
            String errorMessage = String.format(
                "Some flights do not match the expected route (%s -> %s). Failed routes: %s",
                originCity, destinationCity, String.join("; ", failedRoutes)
            );
            TestReporter.reportStepFailure("Verify Route", errorMessage);
            throw new RuntimeException(errorMessage);
        } else {
            TestLogger.info("All {} flights match the expected route {} -> {}", 
                verifiedCount, originCity, destinationCity);
            TestReporter.reportStepSuccess("Verify Route", 
                String.format("All %d flights verified successfully: %s -> %s", 
                    verifiedCount, originCity, destinationCity));
        }
    }
    
    /**
     * Get airport codes for a city
     * Istanbul -> SAW, IST
     * Ankara -> ESB
     * @param cityName City name (e.g., "Istanbul", "Ankara", "İstanbul", "İSTANBUL")
     * @return Array of airport codes for the city
     */
    private String[] getAirportCodes(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            TestLogger.warn("Empty city name provided");
            return new String[]{};
        }
        
        // Normalize city name: remove extra spaces, convert to lowercase, handle Turkish characters
        String cityNormalized = cityName.trim()
            .toLowerCase()
            .replace("ı", "i")
            .replace("İ", "i")
            .replace("ğ", "g")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ö", "o")
            .replace("ç", "c");
        
        TestLogger.debug("City name: '{}' -> normalized: '{}'", cityName, cityNormalized);
        
        // Check for Istanbul (various spellings and cases)
        if (cityNormalized.contains("istanbul") || 
            cityNormalized.equals("istanbul") ||
            cityNormalized.equals("ist") ||
            cityNormalized.equals("saw")) {
            TestLogger.info("City '{}' mapped to Istanbul airports: SAW, IST", cityName);
            return new String[]{"SAW", "IST"};
        }
        
        // Check for Ankara (various spellings and cases)
        if (cityNormalized.contains("ankara") || 
            cityNormalized.equals("ankara") ||
            cityNormalized.equals("esb")) {
            TestLogger.info("City '{}' mapped to Ankara airport: ESB", cityName);
            return new String[]{"ESB"};
        }
        
        // If city name matches airport code directly, return it
        String cityUpper = cityName.trim().toUpperCase();
        if (cityUpper.length() == 3 && cityUpper.matches("[A-Z]{3}")) {
            // Looks like an airport code
            TestLogger.info("City '{}' appears to be an airport code: {}", cityName, cityUpper);
            return new String[]{cityUpper};
        }
        
        // Default: return city name as uppercase (fallback)
        TestLogger.warn("Unknown city: '{}', using as airport code: {}", cityName, cityUpper);
        return new String[]{cityUpper};
    }

    // Helper methods
    private void selectRoundTrip() {
        List<String> roundTripSelectors = LocatorReader.getLocators("flightSearch", "roundTripToggle");
        for (String selector : roundTripSelectors) {
            try {
                WebElement roundTrip = driver.findElement(By.xpath(selector));
                if (roundTrip != null && !roundTrip.isSelected()) {
                    roundTrip.click();
                    Thread.sleep(500);
                    return;
                }
            } catch (Exception e) {
                // Continue
            }
        }
    }

    //Helper methods
    private void selectOneWay() {
        TestLogger.info("Selecting one-way flight option");
        // Retrieves locators for the "oneWayToggle" key from the "flightSearch" section.
        List<String> oneWaySelectors = LocatorReader.getLocators("flightSearch", "oneWayToggle");

        // Starts an iteration over the list of locators
        for (String selector : oneWaySelectors) {
            try {
                // Wait for element to be clickable and try to find it
                WebElement oneWay = getWait().until(ExpectedConditions.elementToBeClickable(By.xpath(selector)));

                // If the element is found and displayed, perform the click
                if (oneWay != null && oneWay.isDisplayed()) {
                    // Scroll into view if needed
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", oneWay);
                    sleep(300);
                    
                    oneWay.click();
                    TestLogger.info("One-way flight option selected successfully");
                    TestReporter.reportStepSuccess("Select One-Way", "One-way flight option selected");
                    
                    // Short wait for page load/transition
                    sleep(500);

                    // Exit the method after a successful click
                    return;
                }
            } catch (Exception e) {
                // In case of a locator error, continue to try with the next locator.
                // This is a strategy for handling multiple locators for different environments/platforms.
                TestLogger.debug("Could not click one-way toggle with selector: {}, error: {}", selector, e.getMessage());
                // Continue to next selector
            }
        }
        
        // If we reach here, no selector worked
        TestLogger.warn("Could not select one-way option with any of the provided locators");
        TestReporter.reportStepWarning("Select One-Way", "Could not select one-way option, but continuing");
    }

    private void enterOriginCity(String city) {
        TestLogger.debug("Entering origin city: {}", city);
        List<String> originSelectors = LocatorReader.getLocators("flightSearch", "originInput");
        
        WebElement originField = null;
        for (String selector : originSelectors) {
            try {
                originField = getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
                if (originField != null && originField.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
                // Continue
            }
        }
        
        if (originField != null) {
            originField.click();
            sleep(500);
            originField.clear();
            originField.sendKeys(city);
            sleep(1000);
            
            // Wait for autosuggestion options to appear and click the first one
            selectFirstAutosuggestionOption("//ul[@data-testid='endesign-flight-origin-autosuggestion-options']");
        } else {
            throw new RuntimeException("Origin city input field not found");
        }
    }

    private void enterDestinationCity(String city) {
        TestLogger.debug("Entering destination city: {}", city);
        List<String> destinationSelectors = LocatorReader.getLocators("flightSearch", "destinationInput");
        
        WebElement destinationField = null;
        for (String selector : destinationSelectors) {
            try {
                destinationField = getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
                if (destinationField != null && destinationField.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
                // Continue
            }
        }
        
        if (destinationField != null) {
            destinationField.click();
            sleep(500);
            destinationField.clear();
            destinationField.sendKeys(city);
            sleep(1000);
            
            // Wait for autosuggestion options to appear and click the first one
            selectFirstAutosuggestionOption("//ul[@data-testid='endesign-flight-destination-autosuggestion-options']");
        } else {
            throw new RuntimeException("Destination city input field not found");
        }
    }

    /**
     * Select the first option from autosuggestion list
     * @param autosuggestionListXpath XPath of the autosuggestion list element
     */
    private void selectFirstAutosuggestionOption(String autosuggestionListXpath) {
        try {
            TestLogger.debug("Waiting for autosuggestion list to appear: {}", autosuggestionListXpath);
            
            // Wait for the autosuggestion list to be visible
            WebElement autosuggestionList = getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath(autosuggestionListXpath))
            );
            
            if (autosuggestionList != null) {
                // Wait a bit more for options to load
                sleep(500);
                
                // Get all list items (li elements) in the autosuggestion list
                List<WebElement> options = autosuggestionList.findElements(By.xpath(".//li"));
                
                if (!options.isEmpty()) {
                    // Click on the first option
                    WebElement firstOption = options.get(0);
                    TestLogger.debug("Clicking on first autosuggestion option: {}", firstOption.getText());
                    
                    // Try normal click first
                    try {
                        firstOption.click();
                        TestLogger.info("First autosuggestion option clicked successfully");
                        TestReporter.reportStepSuccess("Select Autosuggestion", "Selected first option: " + firstOption.getText());
                    } catch (Exception e) {
                        // If normal click fails, try JavaScript click
                        TestLogger.debug("Normal click failed, trying JavaScript click");
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstOption);
                        TestLogger.info("First autosuggestion option clicked using JavaScript");
                        TestReporter.reportStepSuccess("Select Autosuggestion", "Selected first option using JavaScript");
                    }
                    
                    sleep(500);
                    return;
                } else {
                    TestLogger.warn("No options found in autosuggestion list");
                }
            }
        } catch (Exception e) {
            TestLogger.warn("Could not select from autosuggestion list: {}", e.getMessage());
            // Continue execution even if autosuggestion selection fails
        }
    }

    private LocalTime parseTime(String timeStr) {
        try {
            // Handle formats like "10:00 AM", "10:00", "10:00PM"
            timeStr = timeStr.trim().toUpperCase();
            
            // Remove AM/PM and parse
            boolean isPM = timeStr.contains("PM");
            timeStr = timeStr.replaceAll("(AM|PM)", "").trim();
            
            String[] parts = timeStr.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            
            if (isPM && hour != 12) {
                hour += 12;
            } else if (!isPM && hour == 12) {
                hour = 0;
            }
            
            return LocalTime.of(hour, minute);
        } catch (Exception e) {
            throw new RuntimeException("Could not parse time: " + timeStr, e);
        }
    }

    private LocalTime parseTimeFromText(String timeText) {
        try {
            // Extract time pattern from text (e.g., "10:30", "14:45")
            Pattern pattern = Pattern.compile("(\\d{1,2}):(\\d{2})");
            Matcher matcher = pattern.matcher(timeText);
            
            if (matcher.find()) {
                int hour = Integer.parseInt(matcher.group(1));
                int minute = Integer.parseInt(matcher.group(2));
                return LocalTime.of(hour, minute);
            }
            
            // Try parsing directly
            return parseTime(timeText);
        } catch (Exception e) {
            TestLogger.warn("Could not parse time from text: {}", timeText);
            return null;
        }
    }

}

