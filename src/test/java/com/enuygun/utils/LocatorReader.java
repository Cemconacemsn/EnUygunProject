package com.enuygun.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LocatorReader {
    private static JsonObject locators;
    private static final String LOCATORS_FILE = "/locators.json";

    static {
        loadLocators();
    }

    private static void loadLocators() {
        try {
            InputStream inputStream = LocatorReader.class.getResourceAsStream(LOCATORS_FILE);
            if (inputStream == null) {
                throw new RuntimeException("Locators file not found: " + LOCATORS_FILE);
            }
            InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
            locators = JsonParser.parseReader(reader).getAsJsonObject();
            TestLogger.info("Locators loaded successfully from {}", LOCATORS_FILE);
        } catch (Exception e) {
            TestLogger.error("Error loading locators file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to load locators file", e);
        }
    }

    /**
     * Get locators for a specific category and key
     * @param category The category name (e.g., "login", "cookies")
     * @param key The key name (e.g., "loginButton", "emailField")
     * @return List of locator strings (xpath, css, id, etc.)
     */
    public static List<String> getLocators(String category, String key) {
        try {
            if (locators == null) {
                loadLocators();
            }

            JsonObject categoryObj = locators.getAsJsonObject(category);
            if (categoryObj == null) {
                throw new RuntimeException("Category not found: " + category);
            }

            if (!categoryObj.has(key)) {
                throw new RuntimeException("Key '" + key + "' not found in category '" + category + "'");
            }

            List<String> locatorList = new ArrayList<>();
            if (categoryObj.get(key).isJsonArray()) {
                categoryObj.getAsJsonArray(key).forEach(element -> {
                    locatorList.add(element.getAsString());
                });
            } else {
                locatorList.add(categoryObj.get(key).getAsString());
            }

            return locatorList;
        } catch (Exception e) {
            TestLogger.error("Error getting locators for category: {}, key: {}", category, key, e);
            throw new RuntimeException("Failed to get locators", e);
        }
    }

    /**
     * Get a single locator (first one) for a specific category and key
     * @param category The category name
     * @param key The key name
     * @return First locator string
     */
    public static String getLocator(String category, String key) {
        List<String> locators = getLocators(category, key);
        if (locators.isEmpty()) {
            throw new RuntimeException("No locators found for category: " + category + ", key: " + key);
        }
        return locators.get(0);
    }

    /**
     * Reload locators from file (useful for testing or dynamic updates)
     */
    public static void reloadLocators() {
        loadLocators();
    }
}

