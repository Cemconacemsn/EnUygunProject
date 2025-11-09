package com.enuygun.step_impl;

import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Step implementations for payment-service-fee.spec
 * Contains all step methods related to package selection, luggage, support, insurance, and price verification
 */
public class PaymentServiceFeeSteps extends BaseSteps {
    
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

    /**
     * Helper method to extract price from Turkish text format (e.g., "Sadece 369,40 TL" -> 369.40)
     * Handles Turkish number format: dots as thousand separators, commas as decimal separators
     */
    private double extractPriceFromText(String priceText) {
        if (priceText == null || priceText.trim().isEmpty()) {
            throw new RuntimeException("Price text is null or empty");
        }
        
        TestLogger.info("Extracting price from text: '{}'", priceText);
        
        // Remove all non-digit, non-comma, non-dot characters (keep digits, dots, commas)
        String cleaned = priceText.replaceAll("[^0-9,.]", "").trim();
        
        if (cleaned.isEmpty()) {
            throw new RuntimeException("No numeric characters found in price text: " + priceText);
        }
        
        // Turkish format: dots are thousand separators, comma is decimal separator
        // Example: "1.279,99" = 1279.99, "369,40" = 369.40
        // Remove all dots (thousand separators)
        String withoutDots = cleaned.replace(".", "");
        // Replace comma with dot for decimal separator
        String normalized = withoutDots.replace(",", ".");
        
        try {
            double price = Double.parseDouble(normalized);
            TestLogger.info("Extracted price: {} from text: '{}'", price, priceText);
            return price;
        } catch (NumberFormatException e) {
            throw new RuntimeException("Could not parse price from text: " + priceText + " (cleaned: " + cleaned + ", normalized: " + normalized + ")", e);
        }
    }

    @Step("Select <packageType> package from first flight and save price")
    public void selectPackageFromFirstFlightAndSavePrice(String packageType) {
        TestLogger.info("Selecting {} package from first flight and saving price", packageType);
        TestReporter.reportStep("Select Flight Package", "INFO", String.format("Selecting %s package from first flight", packageType));
        
        try {
            // Step 1: Find the first flight summary element
            String firstFlightSummaryXpath = "(//div[@class='flight-summary'])[1]";
            WebElement firstFlightSummary = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(firstFlightSummaryXpath))
            );
            TestLogger.info("First flight summary element found");
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", firstFlightSummary);
            sleep(500);
            
            // Step 2: Extract and save the price from the flight summary
            String priceElementXpath = ".//div[@class='summary-average-price' and @data-testid='flightInfoPrice']";
            WebElement priceElement = firstFlightSummary.findElement(By.xpath(priceElementXpath));
            
            // Get price from data-price attribute
            String priceStr = priceElement.getAttribute("data-price");
            String currency = priceElement.getAttribute("data-currency");
            
            if (priceStr == null || priceStr.trim().isEmpty()) {
                throw new RuntimeException("Price attribute not found or empty in flight summary");
            }
            
            double price = Double.parseDouble(priceStr.trim());
            TestLogger.info("Flight price extracted: {} {}", price, currency != null ? currency : "TRY");
            TestReporter.addMessage(String.format("Flight price: %.2f %s", price, currency != null ? currency : "TRY"));
            
            // Save price to ScenarioDataStore for later comparison
            ScenarioDataStore.put("flightPrice", price);
            ScenarioDataStore.put("flightCurrency", currency != null ? currency : "TRY");
            TestLogger.info("Flight price saved to ScenarioDataStore: {} {}", price, currency != null ? currency : "TRY");
            TestReporter.reportStepSuccess("Save Flight Price", 
                String.format("Flight price saved: %.2f %s", price, currency != null ? currency : "TRY"));
            
            // Step 3: Click on the first flight summary to open package selection
            try {
                firstFlightSummary.click();
                TestLogger.info("Clicked on first flight summary");
                sleep(1000);
            } catch (Exception e) {
                // Try JavaScript click if normal click fails
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstFlightSummary);
                TestLogger.info("Clicked on first flight summary using JavaScript");
                sleep(1000);
            }
            
            // Step 4: Select the package based on packageType parameter
            String packageTypeUpper = packageType.toUpperCase().trim();
            String packageTestId;
            
            switch (packageTypeUpper) {
                case "BASIC":
                    packageTestId = "departureProviderPackageItemBASIC";
                    break;
                case "FLEX":
                    packageTestId = "departureProviderPackageItemFLEX";
                    break;
                case "PREMIUM":
                    packageTestId = "departureProviderPackageItemPREMIUM";
                    break;
                case "BUSINESS":
                    packageTestId = "departureProviderPackageItemBUSINESS";
                    break;
                default:
                    throw new RuntimeException("Invalid package type: " + packageType + ". Valid options: BASIC, FLEX, PREMIUM, BUSINESS");
            }
            
            String packageElementXpath = String.format("//div[@data-testid='%s']", packageTestId);
            TestLogger.info("Selecting package: {} (xpath: {})", packageTypeUpper, packageElementXpath);
            
            WebElement packageElement = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(packageElementXpath))
            );
            
            // Scroll package element into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", packageElement);
            sleep(500);
            
            // Click on the package
            try {
                packageElement.click();
                TestLogger.info("Clicked on {} package", packageTypeUpper);
                sleep(1000);
            } catch (Exception e) {
                // Try JavaScript click if normal click fails
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", packageElement);
                TestLogger.info("Clicked on {} package using JavaScript", packageTypeUpper);
                sleep(1000);
            }
            
            TestReporter.reportStepSuccess("Select Package", 
                String.format("%s package selected successfully", packageTypeUpper));
            
            // Step 5: Extract package price and calculate total
            String packagePriceXpath = String.format("//div[@data-testid='%s']//span[@class='money-int']", packageTestId);
            TestLogger.info("Extracting package price from: {}", packagePriceXpath);
            
            double packagePrice = 0.0;
            try {
                WebElement packagePriceElement = getWait().until(
                    ExpectedConditions.presenceOfElementLocated(By.xpath(packagePriceXpath))
                );
                
                String packagePriceText = packagePriceElement.getText().trim();
                TestLogger.info("Package price text: '{}'", packagePriceText);
                
                // Parse Turkish number format: dots are thousand separators, commas are decimal separators
                // Example: "1.279" = 1279, "1.279,99" = 1279.99
                // Remove all dots (thousand separators) first
                String packagePriceClean = packagePriceText.replace(".", "");
                // Replace comma with dot for decimal separator (if exists)
                packagePriceClean = packagePriceClean.replace(",", ".");
                
                // Try to parse the price
                try {
                    packagePrice = Double.parseDouble(packagePriceClean);
                    TestLogger.info("Package price parsed from money-int: {}", packagePrice);
                } catch (NumberFormatException e) {
                    // If parsing fails, try to extract only digits
                    String digitsOnly = packagePriceText.replaceAll("[^0-9]", "");
                    if (!digitsOnly.isEmpty()) {
                        packagePrice = Double.parseDouble(digitsOnly);
                        TestLogger.info("Package price parsed (digits only): {}", packagePrice);
                    } else {
                        throw new RuntimeException("Could not parse package price from text: " + packagePriceText);
                    }
                }
                
                // Also check for money-decimal span if exists (for decimal part like .99)
                try {
                    String packageDecimalXpath = String.format("//div[@data-testid='%s']//span[@class='money-decimal']", packageTestId);
                    WebElement packageDecimalElement = driver.findElement(By.xpath(packageDecimalXpath));
                    String decimalText = packageDecimalElement.getText().trim();
                    if (!decimalText.isEmpty()) {
                        TestLogger.info("Found money-decimal text: '{}'", decimalText);
                        // Decimal part is usually just digits (e.g., "99" means 0.99)
                        // Remove any non-digit characters and parse
                        String decimalClean = decimalText.replaceAll("[^0-9]", "");
                        if (!decimalClean.isEmpty()) {
                            // Convert to decimal value (e.g., "99" -> 0.99)
                            double decimalValue = Double.parseDouble(decimalClean) / 100.0;
                            packagePrice += decimalValue;
                            TestLogger.info("Added decimal part: {} (from '{}'), total package price: {}", 
                                decimalValue, decimalText, packagePrice);
                        }
                    }
                } catch (Exception e) {
                    TestLogger.debug("No money-decimal span found for package price (this is optional): {}", e.getMessage());
                }
                
                TestReporter.addMessage(String.format("Package price: %.2f %s", packagePrice, currency != null ? currency : "TRY"));
                TestLogger.info("Package price extracted: {} {}", packagePrice, currency != null ? currency : "TRY");
                
            } catch (Exception e) {
                TestLogger.warn("Could not extract package price: {}", e.getMessage());
                TestReporter.reportStepWarning("Extract Package Price", 
                    "Could not extract package price: " + e.getMessage() + ". Continuing with flight price only.");
            }
            
            // Step 6: Calculate total price (flight price + package price)
            double totalPrice = price + packagePrice;
            TestLogger.info("Total price calculated: {} (Flight: {} + Package: {}) {}", 
                totalPrice, price, packagePrice, currency != null ? currency : "TRY");
            TestReporter.addMessage(String.format("Total price: %.2f %s (Flight: %.2f + Package: %.2f)", 
                totalPrice, currency != null ? currency : "TRY", price, packagePrice));
            
            // Save package price and total price to ScenarioDataStore
            ScenarioDataStore.put("packagePrice", packagePrice);
            ScenarioDataStore.put("totalPrice", totalPrice);
            TestLogger.info("Package price and total price saved to ScenarioDataStore - Package: {}, Total: {}", 
                packagePrice, totalPrice);
            TestReporter.reportStepSuccess("Calculate Total Price", 
                String.format("Total price saved: %.2f %s (Flight: %.2f + Package: %.2f)", 
                    totalPrice, currency != null ? currency : "TRY", price, packagePrice));
            
            // Step 7: Click the select button
            String selectButtonXpath = "//button[@data-testid='providerSelectBtn']//div[@class='btn-wrapper']";
            WebElement selectButton = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(selectButtonXpath))
            );
            
            // Scroll select button into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", selectButton);
            sleep(500);
            
            // Click the select button
            try {
                selectButton.click();
                TestLogger.info("Clicked on select button");
                TestReporter.reportStepSuccess("Click Select Button", "Select button clicked successfully");
                sleep(2000); // Wait for page to navigate/update
            } catch (Exception e) {
                // Try JavaScript click if normal click fails
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", selectButton);
                TestLogger.info("Clicked on select button using JavaScript");
                TestReporter.reportStepSuccess("Click Select Button", "Select button clicked using JavaScript");
                sleep(2000);
            }
            
            TestReporter.reportStepSuccess("Select Flight Package", 
                String.format("%s package selected from first flight. Flight price: %.2f, Package price: %.2f, Total: %.2f %s", 
                    packageTypeUpper, price, packagePrice, totalPrice, currency != null ? currency : "TRY"));
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting %s package from first flight: %s", packageType, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Flight Package", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Select additional luggage with <luggageWeight> kg")
    public void selectAdditionalLuggage(String luggageWeight) {
        TestLogger.info("Selecting additional luggage with weight: {} kg", luggageWeight);
        TestReporter.reportStep("Select Additional Luggage", "INFO", 
            String.format("Selecting additional luggage: %s kg", luggageWeight));
        
        try {
            // Get previous total price from ScenarioDataStore
            double previousTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Previous total price from ScenarioDataStore: {}", previousTotalPrice);
            } else if (ScenarioDataStore.get("flightPrice") != null) {
                // If totalPrice doesn't exist, use flightPrice
                previousTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                if (ScenarioDataStore.get("packagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                }
                TestLogger.info("Calculated previous total price from flightPrice and packagePrice: {}", previousTotalPrice);
            } else {
                TestLogger.warn("No previous price found in ScenarioDataStore. Starting with 0.0");
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            // Step 1: Click on luggage dropdown to open it
            String luggageDropdownXpath = "//div[@class='col-md-5 luggage-list__item-select']";
            WebElement luggageDropdown = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(luggageDropdownXpath))
            );
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", luggageDropdown);
            sleep(500);
            
            // Click to open dropdown
            try {
                luggageDropdown.click();
                TestLogger.info("Clicked on luggage dropdown to open it");
                sleep(1000); // Wait for dropdown to open
            } catch (Exception e) {
                // Try JavaScript click if normal click fails
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", luggageDropdown);
                TestLogger.info("Clicked on luggage dropdown using JavaScript");
                sleep(1000);
            }
            
            // Step 2: Select luggage option based on weight parameter
            String luggageWeightTrimmed = luggageWeight.trim();
            double luggagePrice = 0.0;
            WebElement luggageOption = null;
            
            // Check if user wants to skip luggage (0 kg or "none" or "no")
            if (luggageWeightTrimmed.equalsIgnoreCase("0") || 
                luggageWeightTrimmed.equalsIgnoreCase("none") || 
                luggageWeightTrimmed.equalsIgnoreCase("no") ||
                luggageWeightTrimmed.equalsIgnoreCase("")) {
                
                // Select "no luggage" option (data-price='0')
                String noLuggageXpath = "//div[@class='col-md-5 luggage-list__item-select']//div[@data-price='0']";
                TestLogger.info("Selecting no luggage option (data-price='0')");
                
                luggageOption = getWait().until(
                    ExpectedConditions.elementToBeClickable(By.xpath(noLuggageXpath))
                );
                
                // Get price from data-price attribute (should be 0)
                String priceStr = luggageOption.getAttribute("data-price");
                if (priceStr != null && !priceStr.trim().isEmpty()) {
                    luggagePrice = Double.parseDouble(priceStr.trim());
                }
                
                TestLogger.info("No luggage selected. Price: {}", luggagePrice);
                
            } else {
                // Select luggage by weight (e.g., 15 kg, 20 kg, etc.)
                // Weight should be a number like "15", "20", "25", etc.
                try {
                    int weight = Integer.parseInt(luggageWeightTrimmed);
                    String luggageOptionXpath = String.format(
                        "//div[@class='col-md-5 luggage-list__item-select']//div[@data-weight='%d']", 
                        weight
                    );
                    TestLogger.info("Selecting luggage with weight: {} kg (xpath: {})", weight, luggageOptionXpath);
                    
                    luggageOption = getWait().until(
                        ExpectedConditions.elementToBeClickable(By.xpath(luggageOptionXpath))
                    );
                    
                    // Get price from data-price attribute
                    String priceStr = luggageOption.getAttribute("data-price");
                    if (priceStr == null || priceStr.trim().isEmpty()) {
                        throw new RuntimeException("data-price attribute not found for luggage option with weight: " + weight + " kg");
                    }
                    
                    luggagePrice = Double.parseDouble(priceStr.trim());
                    TestLogger.info("Luggage price extracted from data-price: {} for {} kg", luggagePrice, weight);
                    
                } catch (NumberFormatException e) {
                    throw new RuntimeException("Invalid luggage weight format: " + luggageWeight + ". Expected a number (e.g., 15, 20, 25) or '0'/'none'/'no' for no luggage.");
                }
            }
            
            // Step 3: Click on the selected luggage option
            // luggageOption is guaranteed to be non-null here (getWait().until throws exception if not found)
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", luggageOption);
            sleep(300);
            
            try {
                luggageOption.click();
                TestLogger.info("Clicked on luggage option");
                sleep(1000); // Wait for selection to be applied
            } catch (Exception e) {
                // Try JavaScript click if normal click fails
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", luggageOption);
                TestLogger.info("Clicked on luggage option using JavaScript");
                sleep(1000);
            }
            
            // Step 4: Calculate new total price (previous total + luggage price)
            double newTotalPrice = previousTotalPrice + luggagePrice;
            TestLogger.info("New total price calculated: {} (Previous: {} + Luggage: {}) {}", 
                newTotalPrice, previousTotalPrice, luggagePrice, currency);
            TestReporter.addMessage(String.format("Luggage price: %.2f %s", luggagePrice, currency));
            TestReporter.addMessage(String.format("New total price: %.2f %s (Previous: %.2f + Luggage: %.2f)", 
                newTotalPrice, currency, previousTotalPrice, luggagePrice));
            
            // Step 5: Save luggage price and updated total price to ScenarioDataStore
            ScenarioDataStore.put("luggagePrice", luggagePrice);
            ScenarioDataStore.put("luggageWeight", luggageWeightTrimmed);
            ScenarioDataStore.put("totalPrice", newTotalPrice);
            
            TestLogger.info("Luggage price and updated total price saved to ScenarioDataStore - Luggage: {}, Total: {}", 
                luggagePrice, newTotalPrice);
            TestReporter.reportStepSuccess("Select Additional Luggage", 
                String.format("Luggage selected: %s kg, Price: %.2f %s, New total: %.2f %s", 
                    luggageWeightTrimmed, luggagePrice, currency, newTotalPrice, currency));
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting additional luggage with weight %s: %s", luggageWeight, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Additional Luggage", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Select support level <supportType>")
    public void selectSupportLevel(String supportType) {
        TestLogger.info("Selecting support level: {}", supportType);
        TestReporter.reportStep("Select Support Level", "INFO", 
            String.format("Selecting support level: %s", supportType));
        
        try {
            // Get previous total price from ScenarioDataStore
            double previousTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Previous total price from ScenarioDataStore: {}", previousTotalPrice);
            } else if (ScenarioDataStore.get("flightPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                if (ScenarioDataStore.get("packagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("luggagePrice");
                }
                TestLogger.info("Calculated previous total price from components: {}", previousTotalPrice);
            } else {
                TestLogger.warn("No previous price found in ScenarioDataStore. Starting with 0.0");
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            // Determine support type and select appropriate element
            String supportTypeLower = supportType.trim().toLowerCase();
            WebElement supportOption = null;
            double supportPrice = 0.0;
            String supportXpath = null;
            
            if (supportTypeLower.equals("standart") || supportTypeLower.equals("standard") || 
                supportTypeLower.equals("standart destek") || supportTypeLower.equals("standard support")) {
                
                // Standard support - no price, don't add to total
                supportXpath = "//div[@class='standart-select']";
                TestLogger.info("Selecting standard support: {}", supportXpath);
                
            } else if (supportTypeLower.equals("öncelikli") || supportTypeLower.equals("priority") || 
                       supportTypeLower.equals("öncelikli destek") || supportTypeLower.equals("priority support") ||
                       supportTypeLower.equals("tapas")) {
                
                // Priority support - get price from data-price attribute
                supportXpath = "//div[@class='tapas-select']";
                TestLogger.info("Selecting priority support: {}", supportXpath);
                
            } else {
                throw new RuntimeException("Invalid support type: " + supportType + 
                    ". Valid options: 'standart'/'standard', 'öncelikli'/'priority'");
            }
            
            // Find and click the support option
            supportOption = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(supportXpath))
            );
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", supportOption);
            sleep(300);
            
            // Get price if priority support (from data-price attribute)
            if (supportTypeLower.contains("öncelikli") || supportTypeLower.contains("priority") || 
                supportTypeLower.equals("tapas")) {
                String priceStr = supportOption.getAttribute("data-price");
                if (priceStr != null && !priceStr.trim().isEmpty()) {
                    try {
                        supportPrice = Double.parseDouble(priceStr.trim());
                        TestLogger.info("Priority support price extracted from data-price: {}", supportPrice);
                    } catch (NumberFormatException e) {
                        throw new RuntimeException("Could not parse priority support price from data-price: " + priceStr, e);
                    }
                } else {
                    throw new RuntimeException("data-price attribute not found or empty for priority support element");
                }
            }
            
            // Click on the support option
            try {
                supportOption.click();
                TestLogger.info("Clicked on support option: {}", supportTypeLower);
                sleep(1000);
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", supportOption);
                TestLogger.info("Clicked on support option using JavaScript: {}", supportTypeLower);
                sleep(1000);
            }
            
            // Update total price and save to ScenarioDataStore (only for priority support with price > 0)
            if (supportPrice > 0) {
                double newTotalPrice = previousTotalPrice + supportPrice;
                
                ScenarioDataStore.put("supportPrice", supportPrice);
                ScenarioDataStore.put("supportType", supportTypeLower);
                ScenarioDataStore.put("totalPrice", newTotalPrice);
                
                TestLogger.info("Support price saved: {}, New total price: {}", supportPrice, newTotalPrice);
                TestReporter.addMessage(String.format("Support price: %.2f %s", supportPrice, currency));
                TestReporter.addMessage(String.format("New total price: %.2f %s (Previous: %.2f + Support: %.2f)", 
                    newTotalPrice, currency, previousTotalPrice, supportPrice));
                TestReporter.reportStepSuccess("Select Support Level", 
                    String.format("Priority support selected: %.2f %s, New total: %.2f %s", 
                        supportPrice, currency, newTotalPrice, currency));
            } else {
                // Standard support - no price, don't save, just continue
                TestLogger.info("Standard support selected (free). Total price unchanged: {}", previousTotalPrice);
                TestReporter.addMessage("Support: Standard (free, no price added)");
                TestReporter.reportStepSuccess("Select Support Level", 
                    String.format("Standard support selected (free)"));
            }
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting support level %s: %s", supportType, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Support Level", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Select ticket insurance <insuranceChoice>")
    public void selectTicketInsurance(String insuranceChoice) {
        TestLogger.info("Selecting ticket insurance: {}", insuranceChoice);
        TestReporter.reportStep("Select Ticket Insurance", "INFO", 
            String.format("Selecting ticket insurance: %s", insuranceChoice));
        
        try {
            // Get previous total price from ScenarioDataStore
            double previousTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Previous total price from ScenarioDataStore: {}", previousTotalPrice);
            } else if (ScenarioDataStore.get("flightPrice") != null) {
                // If totalPrice doesn't exist, calculate from components
                previousTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                if (ScenarioDataStore.get("packagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("luggagePrice");
                }
                if (ScenarioDataStore.get("supportPrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("supportPrice");
                }
                TestLogger.info("Calculated previous total price from components: {}", previousTotalPrice);
            } else {
                TestLogger.warn("No previous price found in ScenarioDataStore. Starting with 0.0");
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            // Determine insurance choice and select appropriate option
            String insuranceChoiceLower = insuranceChoice.trim().toLowerCase();
            double insurancePrice = 0.0;
            WebElement insuranceOption = null;
            String insuranceOptionXpath = null;
            boolean isYes = false;
            
            if (insuranceChoiceLower.equals("yes") || insuranceChoiceLower.equals("evet") || 
                insuranceChoiceLower.equals("istiyorum") || insuranceChoiceLower.equals("wants") ||
                insuranceChoiceLower.equals("1") || insuranceChoiceLower.equals("true")) {
                
                // Select "Biletim Güvende" (I want ticket insurance)
                insuranceOptionXpath = "//label[@data-testid='assurance-0-label']";
                isYes = true;
                TestLogger.info("Selecting ticket insurance: YES (xpath: {})", insuranceOptionXpath);
                
            } else if (insuranceChoiceLower.equals("no") || insuranceChoiceLower.equals("hayır") || 
                       insuranceChoiceLower.equals("istemiyorum") || insuranceChoiceLower.equals("don't want") ||
                       insuranceChoiceLower.equals("0") || insuranceChoiceLower.equals("false")) {
                
                // Select "Biletim Güvende İstemiyorum" (I don't want ticket insurance)
                insuranceOptionXpath = "//label[@data-testid='assurance-1-label']";
                isYes = false;
                TestLogger.info("Selecting ticket insurance: NO (xpath: {})", insuranceOptionXpath);
                
            } else {
                throw new RuntimeException("Invalid insurance choice: " + insuranceChoice + 
                    ". Valid options: 'yes'/'evet'/'istiyorum' or 'no'/'hayır'/'istemiyorum'");
            }
            
            // Find and click the insurance option
            insuranceOption = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(insuranceOptionXpath))
            );
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", insuranceOption);
            sleep(300);
            
            // Click on the insurance option
            try {
                insuranceOption.click();
                TestLogger.info("Clicked on ticket insurance option: {}", insuranceChoiceLower);
                sleep(1000); // Wait for selection to be applied
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", insuranceOption);
                TestLogger.info("Clicked on ticket insurance option using JavaScript: {}", insuranceChoiceLower);
                sleep(1000);
            }
            
            // Get price if yes selected (from product element after click)
            if (isYes) {
                try {
                    String priceElementXpath = "//div[@data-testid='assurance-product']//div[@class='box-item__header']";
                    WebElement priceElement = getWait().until(
                        ExpectedConditions.presenceOfElementLocated(By.xpath(priceElementXpath))
                    );
                    String priceText = priceElement.getText().trim();
                    
                    if (priceText != null && !priceText.isEmpty()) {
                        insurancePrice = extractPriceFromText(priceText);
                        TestLogger.info("Ticket insurance price extracted from box-item__header: {} (from text: '{}')", insurancePrice, priceText);
                    } else {
                        throw new RuntimeException("Price text is empty in box-item__header element for ticket insurance");
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Could not extract ticket insurance price from assurance-product element: " + e.getMessage(), e);
                }
            }
            
            // Update total price and save to ScenarioDataStore (only if yes selected and price > 0)
            if (isYes && insurancePrice > 0) {
                double newTotalPrice = previousTotalPrice + insurancePrice;
                
                ScenarioDataStore.put("ticketInsurancePrice", insurancePrice);
                ScenarioDataStore.put("ticketInsuranceChoice", insuranceChoiceLower);
                ScenarioDataStore.put("totalPrice", newTotalPrice);
                
                TestLogger.info("Ticket insurance price saved: {}, New total price: {}", insurancePrice, newTotalPrice);
                TestReporter.addMessage(String.format("Ticket insurance price: %.2f %s", insurancePrice, currency));
                TestReporter.addMessage(String.format("New total price: %.2f %s (Previous: %.2f + Insurance: %.2f)", 
                    newTotalPrice, currency, previousTotalPrice, insurancePrice));
                TestReporter.reportStepSuccess("Select Ticket Insurance", 
                    String.format("Ticket insurance: %s, Price: %.2f %s, New total: %.2f %s", 
                        insuranceChoiceLower, insurancePrice, currency, newTotalPrice, currency));
            } else {
                // No selected - don't save price, don't update total
                TestLogger.info("Ticket insurance not selected (NO). Total price unchanged: {}", previousTotalPrice);
                TestReporter.addMessage("Ticket insurance: Not selected (no price added)");
                TestReporter.reportStepSuccess("Select Ticket Insurance", 
                    String.format("Ticket insurance: %s (no price added)", insuranceChoiceLower));
            }
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting ticket insurance %s: %s", insuranceChoice, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Ticket Insurance", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Select travel health refund priority <choice>")
    public void selectTravelHealthRefundPriority(String choice) {
        TestLogger.info("Selecting travel health refund priority: {}", choice);
        TestReporter.reportStep("Select Travel Health Refund Priority", "INFO", 
            String.format("Selecting travel health refund priority: %s", choice));
        
        try {
            // Get previous total price from ScenarioDataStore
            double previousTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Previous total price from ScenarioDataStore: {}", previousTotalPrice);
            } else if (ScenarioDataStore.get("flightPrice") != null) {
                // If totalPrice doesn't exist, calculate from components
                previousTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                if (ScenarioDataStore.get("packagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("luggagePrice");
                }
                if (ScenarioDataStore.get("supportPrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("supportPrice");
                }
                if (ScenarioDataStore.get("ticketInsurancePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("ticketInsurancePrice");
                }
                TestLogger.info("Calculated previous total price from components: {}", previousTotalPrice);
            } else {
                TestLogger.warn("No previous price found in ScenarioDataStore. Starting with 0.0");
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            // Determine choice and select appropriate option
            String choiceLower = choice.trim().toLowerCase();
            double servicePrice = 0.0;
            WebElement serviceOption = null;
            String serviceOptionXpath = null;
            boolean isYes = false;
            
            if (choiceLower.equals("yes") || choiceLower.equals("evet") || 
                choiceLower.equals("istiyorum") || choiceLower.equals("wants") ||
                choiceLower.equals("1") || choiceLower.equals("true")) {
                
                // Select "Seyahat Sağlık İade Önceliği" (I want travel health refund priority)
                serviceOptionXpath = "//label[@data-testid='travel_health_guarantee-0-label']";
                isYes = true;
                TestLogger.info("Selecting travel health refund priority: YES (xpath: {})", serviceOptionXpath);
                
            } else if (choiceLower.equals("no") || choiceLower.equals("hayır") || 
                       choiceLower.equals("istemiyorum") || choiceLower.equals("don't want") ||
                       choiceLower.equals("0") || choiceLower.equals("false")) {
                
                // Select "Seyahat Sağlık İade Önceliği İstemiyorum" (I don't want travel health refund priority)
                serviceOptionXpath = "//label[@data-testid='travel_health_guarantee-1-label']";
                isYes = false;
                TestLogger.info("Selecting travel health refund priority: NO (xpath: {})", serviceOptionXpath);
                
            } else {
                throw new RuntimeException("Invalid travel health refund priority choice: " + choice + 
                    ". Valid options: 'yes'/'evet'/'istiyorum' or 'no'/'hayır'/'istemiyorum'");
            }
            
            // Find and click the service option
            serviceOption = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(serviceOptionXpath))
            );
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", serviceOption);
            sleep(300);
            
            // Click on the service option
            try {
                serviceOption.click();
                TestLogger.info("Clicked on travel health refund priority option: {}", choiceLower);
                sleep(1000); // Wait for selection to be applied
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", serviceOption);
                TestLogger.info("Clicked on travel health refund priority option using JavaScript: {}", choiceLower);
                sleep(1000);
            }
            
            // Get price if yes selected (from product element after click)
            if (isYes) {
                try {
                    String priceElementXpath = "//div[@data-testid='travel_health_guarantee-product']//div[@class='box-item__header']";
                    WebElement priceElement = getWait().until(
                        ExpectedConditions.presenceOfElementLocated(By.xpath(priceElementXpath))
                    );
                    String priceText = priceElement.getText().trim();
                    
                    if (priceText != null && !priceText.isEmpty()) {
                        servicePrice = extractPriceFromText(priceText);
                        TestLogger.info("Travel health refund priority price extracted from box-item__header: {} (from text: '{}')", servicePrice, priceText);
                    } else {
                        throw new RuntimeException("Price text is empty in box-item__header element for travel health refund priority");
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Could not extract travel health refund priority price from travel_health_guarantee-product element: " + e.getMessage(), e);
                }
            }
            
            // Update total price and save to ScenarioDataStore (only if yes selected and price > 0)
            if (isYes && servicePrice > 0) {
                double newTotalPrice = previousTotalPrice + servicePrice;
                
                ScenarioDataStore.put("travelHealthRefundPriorityPrice", servicePrice);
                ScenarioDataStore.put("travelHealthRefundPriorityChoice", choiceLower);
                ScenarioDataStore.put("totalPrice", newTotalPrice);
                
                TestLogger.info("Travel health refund priority price saved: {}, New total price: {}", servicePrice, newTotalPrice);
                TestReporter.addMessage(String.format("Travel health refund priority price: %.2f %s", servicePrice, currency));
                TestReporter.addMessage(String.format("New total price: %.2f %s (Previous: %.2f + Service: %.2f)", 
                    newTotalPrice, currency, previousTotalPrice, servicePrice));
                TestReporter.reportStepSuccess("Select Travel Health Refund Priority", 
                    String.format("Travel health refund priority: %s, Price: %.2f %s, New total: %.2f %s", 
                        choiceLower, servicePrice, currency, newTotalPrice, currency));
            } else {
                // No selected - don't save price, don't update total
                TestLogger.info("Travel health refund priority not selected (NO). Total price unchanged: {}", previousTotalPrice);
                TestReporter.addMessage("Travel health refund priority: Not selected (no price added)");
                TestReporter.reportStepSuccess("Select Travel Health Refund Priority", 
                    String.format("Travel health refund priority: %s (no price added)", choiceLower));
            }
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting travel health refund priority %s: %s", choice, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Travel Health Refund Priority", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Select priority refund guarantee <choice>")
    public void selectPriorityRefundGuarantee(String choice) {
        TestLogger.info("Selecting priority refund guarantee: {}", choice);
        TestReporter.reportStep("Select Priority Refund Guarantee", "INFO", 
            String.format("Selecting priority refund guarantee: %s", choice));
        
        try {
            // Get previous total price from ScenarioDataStore
            double previousTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                previousTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Previous total price from ScenarioDataStore: {}", previousTotalPrice);
            } else if (ScenarioDataStore.get("flightPrice") != null) {
                // If totalPrice doesn't exist, calculate from components
                previousTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                if (ScenarioDataStore.get("packagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("luggagePrice");
                }
                if (ScenarioDataStore.get("supportPrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("supportPrice");
                }
                if (ScenarioDataStore.get("ticketInsurancePrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("ticketInsurancePrice");
                }
                if (ScenarioDataStore.get("travelHealthRefundPriorityPrice") != null) {
                    previousTotalPrice += (Double) ScenarioDataStore.get("travelHealthRefundPriorityPrice");
                }
                TestLogger.info("Calculated previous total price from components: {}", previousTotalPrice);
            } else {
                TestLogger.warn("No previous price found in ScenarioDataStore. Starting with 0.0");
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            // Determine choice and select appropriate option
            String choiceLower = choice.trim().toLowerCase();
            double servicePrice = 0.0;
            WebElement serviceOption = null;
            String serviceOptionXpath = null;
            boolean isYes = false;
            
            if (choiceLower.equals("yes") || choiceLower.equals("evet") || 
                choiceLower.equals("istiyorum") || choiceLower.equals("wants") ||
                choiceLower.equals("1") || choiceLower.equals("true")) {
                
                // Select "Öncelikli İade Güvencesi" (I want priority refund guarantee)
                serviceOptionXpath = "//label[@data-testid='refund_priority_guarantee-0-label']";
                isYes = true;
                TestLogger.info("Selecting priority refund guarantee: YES (xpath: {})", serviceOptionXpath);
                
            } else if (choiceLower.equals("no") || choiceLower.equals("hayır") || 
                       choiceLower.equals("istemiyorum") || choiceLower.equals("don't want") ||
                       choiceLower.equals("0") || choiceLower.equals("false")) {
                
                // Select "Öncelikli İade Güvencesi İstemiyorum" (I don't want priority refund guarantee)
                serviceOptionXpath = "//label[@data-testid='refund_priority_guarantee-1-label']";
                isYes = false;
                TestLogger.info("Selecting priority refund guarantee: NO (xpath: {})", serviceOptionXpath);
                
            } else {
                throw new RuntimeException("Invalid priority refund guarantee choice: " + choice + 
                    ". Valid options: 'yes'/'evet'/'istiyorum' or 'no'/'hayır'/'istemiyorum'");
            }
            
            // Find and click the service option
            serviceOption = getWait().until(
                ExpectedConditions.elementToBeClickable(By.xpath(serviceOptionXpath))
            );
            
            // Scroll into view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", serviceOption);
            sleep(300);
            
            // Click on the service option
            try {
                serviceOption.click();
                TestLogger.info("Clicked on priority refund guarantee option: {}", choiceLower);
                sleep(1000); // Wait for selection to be applied
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", serviceOption);
                TestLogger.info("Clicked on priority refund guarantee option using JavaScript: {}", choiceLower);
                sleep(1000);
            }
            
            // Get price if yes selected (from product element after click)
            if (isYes) {
                try {
                    String priceElementXpath = "//div[@data-testid='refund_priority_guarantee-product']//div[@class='box-item__header']";
                    WebElement priceElement = getWait().until(
                        ExpectedConditions.presenceOfElementLocated(By.xpath(priceElementXpath))
                    );
                    String priceText = priceElement.getText().trim();
                    
                    if (priceText != null && !priceText.isEmpty()) {
                        servicePrice = extractPriceFromText(priceText);
                        TestLogger.info("Priority refund guarantee price extracted from box-item__header: {} (from text: '{}')", servicePrice, priceText);
                    } else {
                        throw new RuntimeException("Price text is empty in box-item__header element for priority refund guarantee");
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Could not extract priority refund guarantee price from refund_priority_guarantee-product element: " + e.getMessage(), e);
                }
            }
            
            // Update total price and save to ScenarioDataStore (only if yes selected and price > 0)
            if (isYes && servicePrice > 0) {
                double newTotalPrice = previousTotalPrice + servicePrice;
                
                ScenarioDataStore.put("priorityRefundGuaranteePrice", servicePrice);
                ScenarioDataStore.put("priorityRefundGuaranteeChoice", choiceLower);
                ScenarioDataStore.put("totalPrice", newTotalPrice);
                
                TestLogger.info("Priority refund guarantee price saved: {}, New total price: {}", servicePrice, newTotalPrice);
                TestReporter.addMessage(String.format("Priority refund guarantee price: %.2f %s", servicePrice, currency));
                TestReporter.addMessage(String.format("New total price: %.2f %s (Previous: %.2f + Service: %.2f)", 
                    newTotalPrice, currency, previousTotalPrice, servicePrice));
                TestReporter.reportStepSuccess("Select Priority Refund Guarantee", 
                    String.format("Priority refund guarantee: %s, Price: %.2f %s, New total: %.2f %s", 
                        choiceLower, servicePrice, currency, newTotalPrice, currency));
            } else {
                // No selected - don't save price, don't update total
                TestLogger.info("Priority refund guarantee not selected (NO). Total price unchanged: {}", previousTotalPrice);
                TestReporter.addMessage("Priority refund guarantee: Not selected (no price added)");
                TestReporter.reportStepSuccess("Select Priority Refund Guarantee", 
                    String.format("Priority refund guarantee: %s (no price added)", choiceLower));
            }
                    
        } catch (Exception e) {
            String errorMsg = String.format("Error selecting priority refund guarantee %s: %s", choice, e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Select Priority Refund Guarantee", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Step("Verify total price matches flight info price")
    public void verifyTotalPriceMatchesFlightInfoPrice() {
        TestLogger.info("Verifying total price matches flight info price");
        TestReporter.reportStep("Verify Total Price", "INFO", "Verifying total price matches flight info price");
        
        try {
            // Step 1: Get calculated total price from ScenarioDataStore
            double calculatedTotalPrice = 0.0;
            String currency = "TRY";
            
            if (ScenarioDataStore.get("totalPrice") != null) {
                calculatedTotalPrice = (Double) ScenarioDataStore.get("totalPrice");
                TestLogger.info("Calculated total price from ScenarioDataStore: {}", calculatedTotalPrice);
            } else {
                // If totalPrice doesn't exist, calculate from all components
                if (ScenarioDataStore.get("flightPrice") != null) {
                    calculatedTotalPrice = (Double) ScenarioDataStore.get("flightPrice");
                    TestLogger.info("Starting with flight price: {}", calculatedTotalPrice);
                    
                    if (ScenarioDataStore.get("packagePrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("packagePrice");
                        TestLogger.info("Added package price: {}", ScenarioDataStore.get("packagePrice"));
                    }
                    if (ScenarioDataStore.get("luggagePrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("luggagePrice");
                        TestLogger.info("Added luggage price: {}", ScenarioDataStore.get("luggagePrice"));
                    }
                    if (ScenarioDataStore.get("supportPrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("supportPrice");
                        TestLogger.info("Added support price: {}", ScenarioDataStore.get("supportPrice"));
                    }
                    if (ScenarioDataStore.get("ticketInsurancePrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("ticketInsurancePrice");
                        TestLogger.info("Added ticket insurance price: {}", ScenarioDataStore.get("ticketInsurancePrice"));
                    }
                    if (ScenarioDataStore.get("travelHealthRefundPriorityPrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("travelHealthRefundPriorityPrice");
                        TestLogger.info("Added travel health refund priority price: {}", ScenarioDataStore.get("travelHealthRefundPriorityPrice"));
                    }
                    if (ScenarioDataStore.get("priorityRefundGuaranteePrice") != null) {
                        calculatedTotalPrice += (Double) ScenarioDataStore.get("priorityRefundGuaranteePrice");
                        TestLogger.info("Added priority refund guarantee price: {}", ScenarioDataStore.get("priorityRefundGuaranteePrice"));
                    }
                } else {
                    throw new RuntimeException("No total price or flight price found in ScenarioDataStore. Cannot verify price.");
                }
            }
            
            if (ScenarioDataStore.get("flightCurrency") != null) {
                currency = (String) ScenarioDataStore.get("flightCurrency");
            }
            
            TestLogger.info("Final calculated total price: {} {}", calculatedTotalPrice, currency);
            TestReporter.addMessage(String.format("Calculated total price: %.2f %s", calculatedTotalPrice, currency));
            
            // Step 2: Get price from flight info element on page
            String flightInfoPriceXpath = "//div[@data-testid='flightInfoPrice']";
            WebElement flightInfoPriceElement = getWait().until(
                ExpectedConditions.presenceOfElementLocated(By.xpath(flightInfoPriceXpath))
            );
            
            // Get price from data-price attribute
            String pagePriceStr = flightInfoPriceElement.getAttribute("data-price");
            if (pagePriceStr == null || pagePriceStr.trim().isEmpty()) {
                throw new RuntimeException("data-price attribute not found or empty in flightInfoPrice element");
            }
            
            double pagePrice = Double.parseDouble(pagePriceStr.trim());
            TestLogger.info("Flight info price from page: {} {}", pagePrice, currency);
            TestReporter.addMessage(String.format("Flight info price from page: %.2f %s", pagePrice, currency));
            
            // Step 3: Compare prices (with small tolerance for floating point comparison)
            double tolerance = 0.01; // Allow 0.01 difference for floating point precision
            double difference = Math.abs(calculatedTotalPrice - pagePrice);
            
            TestLogger.info("Price comparison - Calculated: {}, Page: {}, Difference: {}", 
                calculatedTotalPrice, pagePrice, difference);
            TestReporter.addMessage(String.format("Price difference: %.2f %s", difference, currency));
            
            if (difference <= tolerance) {
                // Prices match (within tolerance)
                String successMsg = String.format("Price verification successful! Calculated: %.2f %s, Page: %.2f %s", 
                    calculatedTotalPrice, currency, pagePrice, currency);
                TestLogger.info(successMsg);
                TestReporter.reportStepSuccess("Verify Total Price", successMsg);
                TestReporter.addMessage("✓ Prices match!");
                
                // Log price breakdown for reference
                StringBuilder priceBreakdown = new StringBuilder("\n=== Price Breakdown ===\n");
                if (ScenarioDataStore.get("flightPrice") != null) {
                    priceBreakdown.append(String.format("Flight Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("flightPrice"), currency));
                }
                if (ScenarioDataStore.get("packagePrice") != null) {
                    priceBreakdown.append(String.format("Package Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("packagePrice"), currency));
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    priceBreakdown.append(String.format("Luggage Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("luggagePrice"), currency));
                }
                if (ScenarioDataStore.get("supportPrice") != null) {
                    priceBreakdown.append(String.format("Support Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("supportPrice"), currency));
                }
                if (ScenarioDataStore.get("ticketInsurancePrice") != null) {
                    priceBreakdown.append(String.format("Ticket Insurance Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("ticketInsurancePrice"), currency));
                }
                if (ScenarioDataStore.get("travelHealthRefundPriorityPrice") != null) {
                    priceBreakdown.append(String.format("Travel Health Refund Priority Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("travelHealthRefundPriorityPrice"), currency));
                }
                if (ScenarioDataStore.get("priorityRefundGuaranteePrice") != null) {
                    priceBreakdown.append(String.format("Priority Refund Guarantee Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("priorityRefundGuaranteePrice"), currency));
                }
                priceBreakdown.append(String.format("Total: %.2f %s", calculatedTotalPrice, currency));
                TestReporter.addMessage(priceBreakdown.toString());
                
            } else {
                // Prices don't match
                String errorMsg = String.format(
                    "Price verification FAILED! Calculated total: %.2f %s, Page price: %.2f %s, Difference: %.2f %s",
                    calculatedTotalPrice, currency, pagePrice, currency, difference, currency
                );
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Verify Total Price", errorMsg);
                TestReporter.addMessage("✗ Prices do NOT match!");
                
                // Log price breakdown for debugging
                StringBuilder priceBreakdown = new StringBuilder("\n=== Price Breakdown (for debugging) ===\n");
                if (ScenarioDataStore.get("flightPrice") != null) {
                    priceBreakdown.append(String.format("Flight Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("flightPrice"), currency));
                }
                if (ScenarioDataStore.get("packagePrice") != null) {
                    priceBreakdown.append(String.format("Package Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("packagePrice"), currency));
                }
                if (ScenarioDataStore.get("luggagePrice") != null) {
                    priceBreakdown.append(String.format("Luggage Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("luggagePrice"), currency));
                }
                if (ScenarioDataStore.get("supportPrice") != null) {
                    priceBreakdown.append(String.format("Support Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("supportPrice"), currency));
                }
                if (ScenarioDataStore.get("ticketInsurancePrice") != null) {
                    priceBreakdown.append(String.format("Ticket Insurance Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("ticketInsurancePrice"), currency));
                }
                if (ScenarioDataStore.get("travelHealthRefundPriorityPrice") != null) {
                    priceBreakdown.append(String.format("Travel Health Refund Priority Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("travelHealthRefundPriorityPrice"), currency));
                }
                if (ScenarioDataStore.get("priorityRefundGuaranteePrice") != null) {
                    priceBreakdown.append(String.format("Priority Refund Guarantee Price: %.2f %s\n", 
                        (Double) ScenarioDataStore.get("priorityRefundGuaranteePrice"), currency));
                }
                priceBreakdown.append(String.format("Calculated Total: %.2f %s\n", calculatedTotalPrice, currency));
                priceBreakdown.append(String.format("Page Price: %.2f %s\n", pagePrice, currency));
                priceBreakdown.append(String.format("Difference: %.2f %s", difference, currency));
                TestReporter.addMessage(priceBreakdown.toString());
                
                throw new RuntimeException(errorMsg);
            }
            
        } catch (Exception e) {
            String errorMsg = String.format("Error verifying total price: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Verify Total Price", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
}

