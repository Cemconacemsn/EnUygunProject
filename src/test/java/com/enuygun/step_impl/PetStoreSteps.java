package com.enuygun.step_impl;

import com.enuygun.model.Pet;
import com.enuygun.utils.TestLogger;
import com.enuygun.utils.TestReporter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.thoughtworks.gauge.Step;
import com.thoughtworks.gauge.datastore.ScenarioDataStore;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static io.restassured.RestAssured.given;

/**
 * Step implementations for Petstore API CRUD operations
 */
public class PetStoreSteps {
    
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    // Response time threshold in milliseconds (3 seconds)
    private static final long RESPONSE_TIME_THRESHOLD_MS = 3000;
    private static final Random random = new Random();
    
    static {
        RestAssured.baseURI = "https://petstore.swagger.io/v2";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
    
    /**
     * Generates a 5-digit random ID (10000-99999)
     */
    private long generateFiveDigitId() {
        return 10000L + random.nextInt(90000);
    }
    
    @Step("Create a pet named <petName> with category <categoryName> and status <status>")
    public void createPetWithCategory(String petName, String categoryName, String status) {
        createPetWithDetails(petName, status, categoryName, null, null);
    }
    
    @Step("Create a pet named <petName> with category <categoryName>, status <status>, photoUrls <photoUrls> and tags <tags>")
    public void createPetWithFullDetails(String petName, String categoryName, String status, String photoUrls, String tags) {
        createPetWithDetails(petName, status, categoryName, photoUrls, tags);
    }
    
    /**
     * Creates a pet with dynamic details
     * @param petName Pet name
     * @param status Pet status (available, pending, sold)
     * @param categoryName Category name (optional, default: "Dog")
     * @param photoUrls Comma-separated photo URLs (optional)
     * @param tags Comma-separated tags in format "id:name,id:name" (optional)
     */
    private void createPetWithDetails(String petName, String status, String categoryName, String photoUrls, String tags) {
        TestLogger.info("Creating pet with name: {} and status: {}", petName, status);
        TestReporter.reportStep("Create Pet", "INFO", String.format("Creating pet: %s with status: %s", petName, status));
        
        try {
            // Generate a 5-digit ID for the pet
            long petId = generateFiveDigitId();
            TestLogger.info("Generated pet ID: {}", petId);
            
            // Create pet object
            Pet pet = new Pet();
            pet.setId(petId);
            pet.setName(petName);
            
            // Set category - default to "Dog" if not specified
            Pet.Category category = new Pet.Category();
            if (categoryName == null || categoryName.trim().isEmpty()) {
                categoryName = "Dog";
            }
            category.setId(1L);
            category.setName(categoryName);
            pet.setCategory(category);
            
            // Set photo URLs - dynamic based on pet name
            List<String> photoUrlList = new ArrayList<>();
            if (photoUrls != null && !photoUrls.trim().isEmpty()) {
                String[] urls = photoUrls.split(",");
                for (String url : urls) {
                    photoUrlList.add(url.trim());
                }
            } else {
                // Generate default photo URLs based on pet name
                String petNameLower = petName.toLowerCase().replaceAll("\\s+", "");
                photoUrlList.add(String.format("https://example.com/images/%s1.jpg", petNameLower));
                photoUrlList.add(String.format("https://example.com/images/%s2.jpg", petNameLower));
            }
            pet.setPhotoUrls(photoUrlList);
            
            // Set tags - dynamic
            List<Pet.Tag> tagList = new ArrayList<>();
            if (tags != null && !tags.trim().isEmpty()) {
                // Parse tags in format "id:name,id:name" or just "name,name"
                String[] tagArray = tags.split(",");
                for (int i = 0; i < tagArray.length; i++) {
                    String tagStr = tagArray[i].trim();
                    Pet.Tag tag = new Pet.Tag();
                    
                    if (tagStr.contains(":")) {
                        // Format: id:name
                        String[] parts = tagStr.split(":");
                        tag.setId(Long.parseLong(parts[0].trim()));
                        tag.setName(parts[1].trim());
                    } else {
                        // Format: name only
                        tag.setId(100L + i);
                        tag.setName(tagStr);
                    }
                    tagList.add(tag);
                }
            } else {
                // Generate default tags based on category
                Pet.Tag tag1 = new Pet.Tag();
                tag1.setId(101L);
                if (categoryName.equalsIgnoreCase("Dog")) {
                    tag1.setName("GoldenRetriever");
                } else if (categoryName.equalsIgnoreCase("Cat")) {
                    tag1.setName("Persian");
                } else {
                    tag1.setName("Pet");
                }
                tagList.add(tag1);
                
                Pet.Tag tag2 = new Pet.Tag();
                tag2.setId(102L);
                tag2.setName("Friendly");
                tagList.add(tag2);
            }
            pet.setTags(tagList);
            
            // Set status
            pet.setStatus(status);
            
            // Convert to JSON
            String jsonBody = gson.toJson(pet);
            TestLogger.info("Request body: {}", jsonBody);
            TestReporter.addMessage("Request Body:\n" + jsonBody);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .contentType("application/json")
                    .body(pet)
                    .when()
                    .post("/pet");
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log and validate response time
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestReporter.addMessage(String.format("Response time: %d ms", responseTime));
            validateResponseTime(responseTime, "POST /pet");
            TestLogger.debug("Response body: {}", responseBody);
            
            // Verify response
            if (statusCode == 200) {
                // Store pet ID for later use
                ScenarioDataStore.put("petId", petId);
                ScenarioDataStore.put("petName", petName);
                String successMsg = String.format("Pet '%s' created successfully with ID: %d", petName, petId);
                TestReporter.reportStepSuccess("Create Pet", successMsg);
                TestReporter.addMessage(String.format("Created pet: %s (ID: %d)", petName, petId));
                TestReporter.addMessage(String.format("You can now use this ID (%d) to get the pet", petId));
            } else {
                String errorMsg = String.format("Failed to create pet. Status: %d, Response: %s", statusCode, responseBody);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Create Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            }
            
        } catch (Exception e) {
            String errorMsg = String.format("Error creating pet: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Create Pet", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    @Step("Try to create pet without name field")
    public void createPetWithoutName() {
        TestLogger.info("Attempting to create pet without name field (negative test)");
        TestReporter.reportStep("Create Pet Negative", "INFO", "Attempting to create pet without name field");
        
        try {
            // Generate a 5-digit ID for the pet
            long petId = generateFiveDigitId();
            
            // Create pet object without name
            Pet pet = new Pet();
            pet.setId(petId);
            // Name is intentionally not set (null)
            
            // Set category
            Pet.Category category = new Pet.Category();
            category.setId(1L);
            category.setName("Dog");
            pet.setCategory(category);
            
            // Set photo URLs
            List<String> photoUrlList = new ArrayList<>();
            photoUrlList.add("https://example.com/images/pet1.jpg");
            pet.setPhotoUrls(photoUrlList);
            
            // Set status
            pet.setStatus("available");
            
            // Convert to JSON
            String jsonBody = gson.toJson(pet);
            TestLogger.info("Request body (without name): {}", jsonBody);
            TestReporter.addMessage("Request Body (without name):");
            TestReporter.addMessage(jsonBody);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .contentType("application/json")
                    .body(pet)
                    .when()
                    .post("/pet");
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log response
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage(String.format("Response status: %d", statusCode));
            TestReporter.addMessage("Response body: " + responseBody);
            
            // Verify that request failed (400 Bad Request expected)
            if (statusCode == 400 || statusCode == 405) {
                TestReporter.reportStepSuccess("Create Pet Negative", 
                    String.format("Negative test passed: Expected error received (Status: %d)", statusCode));
                TestReporter.addMessage("Negative test passed: API correctly rejected invalid request");
            } else if (statusCode == 200) {
                // If API accepts invalid data, this is a problem
                TestReporter.reportStepWarning("Create Pet Negative", 
                    "Warning: API accepted pet without name field (Status: 200)");
            } else {
                TestReporter.reportStepWarning("Create Pet Negative", 
                    String.format("Unexpected status code: %d", statusCode));
            }
            
        } catch (Exception e) {
            TestLogger.error("Error in negative test: {}", e.getMessage(), e);
            TestReporter.reportStepFailure("Create Pet Negative", "Error: " + e.getMessage());
        }
    }
    
    @Step("Get pet with id <petId>")
    public void getPetById(String petId) {
        try {
            Long id = Long.parseLong(petId);
            getPetById(id, null);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        }
    }
    
    /**
     * Gets a pet by ID
     * @param petId Pet ID
     * @param expectedName Expected pet name (optional, for validation)
     */
    private void getPetById(Long petId, String expectedName) {
        TestLogger.info("Sending GET request to /pet/{}", petId);
        TestReporter.addMessage(String.format("Request: GET /pet/%d", petId));
        
        try {
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .accept("application/json")
                    .when()
                    .get("/pet/{id}", petId);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log and validate response time
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestReporter.addMessage(String.format("Response time: %d ms", responseTime));
            validateResponseTime(responseTime, "GET /pet/{id}");
            
            // Log and display response body
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage("Response Body:");
            TestReporter.addMessage(responseBody);
            
            // Verify response
            if (statusCode == 200) {
                // Parse response
                Pet pet = gson.fromJson(responseBody, Pet.class);
                
                // Format and display detailed pet information
                StringBuilder petDetails = new StringBuilder();
                petDetails.append("\n=== Pet Details ===\n");
                petDetails.append(String.format("ID: %d\n", pet.getId()));
                petDetails.append(String.format("Name: %s\n", pet.getName()));
                petDetails.append(String.format("Status: %s\n", pet.getStatus()));
                
                if (pet.getCategory() != null) {
                    petDetails.append(String.format("Category: %s (ID: %d)\n", 
                            pet.getCategory().getName(), pet.getCategory().getId()));
                }
                
                if (pet.getPhotoUrls() != null && !pet.getPhotoUrls().isEmpty()) {
                    petDetails.append("Photo URLs:\n");
                    for (String url : pet.getPhotoUrls()) {
                        petDetails.append(String.format("  - %s\n", url));
                    }
                }
                
                if (pet.getTags() != null && !pet.getTags().isEmpty()) {
                    petDetails.append("Tags:\n");
                    for (Pet.Tag tag : pet.getTags()) {
                        petDetails.append(String.format("  - %s (ID: %d)\n", tag.getName(), tag.getId()));
                    }
                }
                
                TestLogger.info("Pet details:\n{}", petDetails.toString());
                TestReporter.addMessage(petDetails.toString());
                
                TestReporter.reportStepSuccess("Get Pet", String.format("Pet retrieved successfully (ID: %d, Name: %s)", 
                        pet.getId(), pet.getName()));
                TestReporter.addMessage(String.format("Retrieved pet: %s (ID: %d, Status: %s)", 
                        pet.getName(), pet.getId(), pet.getStatus()));
                
                // Verify pet name if expected name is provided
                if (expectedName != null && !expectedName.trim().isEmpty()) {
                    if (!expectedName.equals(pet.getName())) {
                        String errorMsg = String.format("Pet name mismatch. Expected: %s, Actual: %s", expectedName, pet.getName());
                        TestLogger.warn(errorMsg);
                        TestReporter.reportStepWarning("Get Pet", errorMsg);
                    }
                }
                
                // Store pet data
                ScenarioDataStore.put("retrievedPet", pet);
                ScenarioDataStore.put("petId", pet.getId());
                ScenarioDataStore.put("petName", pet.getName());
            } else if (statusCode == 404) {
                String errorMsg = String.format("Pet with ID %d not found (404)", petId);
                TestLogger.error(errorMsg);
                TestLogger.info("Response body: {}", responseBody);
                TestReporter.addMessage("Response Body:");
                TestReporter.addMessage(responseBody);
                TestReporter.reportStepFailure("Get Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            } else {
                String errorMsg = String.format("Failed to get pet. Status: %d", statusCode);
                TestLogger.error(errorMsg);
                TestLogger.info("Response body: {}", responseBody);
                TestReporter.addMessage("Response Body:");
                TestReporter.addMessage(responseBody);
                TestReporter.reportStepFailure("Get Pet", errorMsg);
                throw new RuntimeException(String.format("%s, Response: %s", errorMsg, responseBody));
            }
            
        } catch (Exception e) {
            String errorMsg = String.format("Error getting pet: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Get Pet", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    @Step("Try to get pet with non-existent id <petId>")
    public void getPetWithNonExistentId(String petId) {
        TestLogger.info("Attempting to get pet with non-existent ID: {} (negative test)", petId);
        TestReporter.reportStep("Get Pet Negative", "INFO", String.format("Attempting to get pet with non-existent ID: %s", petId));
        
        try {
            Long id = Long.parseLong(petId);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .accept("application/json")
                    .when()
                    .get("/pet/{id}", id);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log response
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage(String.format("Response status: %d", statusCode));
            TestReporter.addMessage("Response body: " + responseBody);
            
            // Verify that request failed with 404
            if (statusCode == 404) {
                TestReporter.reportStepSuccess("Get Pet Negative", 
                    "Negative test passed: Expected 404 Not Found for non-existent pet");
                TestReporter.addMessage("Negative test passed: API correctly returned 404 for non-existent pet");
            } else {
                String errorMsg = String.format("Negative test failed: Expected 404 but got %d", statusCode);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Get Pet Negative", errorMsg);
                throw new RuntimeException(errorMsg);
            }
            
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        } catch (Exception e) {
            String errorMsg = String.format("Error in negative test: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Get Pet Negative", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    @Step("Update pet with id <petId> name to <newName> and status to <newStatus>")
    public void updatePetById(String petId, String newName, String newStatus) {
        try {
            Long id = Long.parseLong(petId);
            updatePetById(id, newName, newStatus);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        }
    }
    
    /**
     * Updates a pet by ID with new name and/or status
     * @param petId Pet ID
     * @param newName New pet name (optional, if null existing name is kept)
     * @param newStatus New pet status (optional, if null existing status is kept)
     */
    private void updatePetById(Long petId, String newName, String newStatus) {
        TestLogger.info("Updating pet with ID: {} - Name: {}, Status: {}", petId, newName != null ? newName : "unchanged", newStatus != null ? newStatus : "unchanged");
        TestReporter.reportStep("Update Pet", "INFO", String.format("Updating pet with ID: %d", petId));
        
        try {
            // First, get the current pet data
            TestLogger.info("Fetching current pet data for ID: {}", petId);
            Pet pet = getPetByIdForUpdate(petId);
            
            // Update name if provided
            if (newName != null && !newName.trim().isEmpty()) {
                TestLogger.info("Updating pet name from '{}' to '{}'", pet.getName(), newName);
                pet.setName(newName);
            }
            
            // Update status if provided
            if (newStatus != null && !newStatus.trim().isEmpty()) {
                TestLogger.info("Updating pet status from '{}' to '{}'", pet.getStatus(), newStatus);
                pet.setStatus(newStatus);
            }
            
            // Convert to JSON
            String jsonBody = gson.toJson(pet);
            TestLogger.info("Request body: {}", jsonBody);
            TestReporter.addMessage("Request Body:");
            TestReporter.addMessage(jsonBody);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .contentType("application/json")
                    .body(pet)
                    .when()
                    .put("/pet");
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log and validate response time
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestReporter.addMessage(String.format("Response time: %d ms", responseTime));
            validateResponseTime(responseTime, "PUT /pet");
            
            // Log and display response body
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage("Response Body:");
            TestReporter.addMessage(responseBody);
            
            // Verify response
            if (statusCode == 200) {
                // Parse updated pet
                Pet updatedPet = gson.fromJson(responseBody, Pet.class);
                
                // Display updated pet details
                StringBuilder updateDetails = new StringBuilder();
                updateDetails.append("\n=== Updated Pet Details ===\n");
                updateDetails.append(String.format("ID: %d\n", updatedPet.getId()));
                updateDetails.append(String.format("Name: %s\n", updatedPet.getName()));
                updateDetails.append(String.format("Status: %s\n", updatedPet.getStatus()));
                
                if (updatedPet.getCategory() != null) {
                    updateDetails.append(String.format("Category: %s (ID: %d)\n", 
                            updatedPet.getCategory().getName(), updatedPet.getCategory().getId()));
                }
                
                TestLogger.info("Updated pet details:\n{}", updateDetails.toString());
                TestReporter.addMessage(updateDetails.toString());
                
                String successMsg = String.format("Pet updated successfully (ID: %d, Name: %s, Status: %s)", 
                        updatedPet.getId(), updatedPet.getName(), updatedPet.getStatus());
                TestReporter.reportStepSuccess("Update Pet", successMsg);
                
                // Update stored pet data
                ScenarioDataStore.put("retrievedPet", updatedPet);
                ScenarioDataStore.put("petId", updatedPet.getId());
                ScenarioDataStore.put("petName", updatedPet.getName());
            } else if (statusCode == 404) {
                String errorMsg = String.format("Pet with ID %d not found (404)", petId);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Update Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            } else {
                String errorMsg = String.format("Failed to update pet. Status: %d, Response: %s", statusCode, responseBody);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Update Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            }
            
        } catch (Exception e) {
            String errorMsg = String.format("Error updating pet: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Update Pet", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    @Step("Try to update pet with non-existent id <petId> name to <newName> and status to <newStatus>")
    public void updatePetWithNonExistentId(String petId, String newName, String newStatus) {
        TestLogger.info("Attempting to update pet with non-existent ID: {} (negative test)", petId);
        TestReporter.reportStep("Update Pet Negative", "INFO", String.format("Attempting to update pet with non-existent ID: %s", petId));
        
        try {
            Long id = Long.parseLong(petId);
            
            // Try to get the pet first (should fail with 404)
            try {
                getPetByIdForUpdate(id);
                // If we get here, pet exists - this is unexpected for negative test
                TestReporter.reportStepWarning("Update Pet Negative", 
                    "Warning: Pet with ID " + id + " exists. This may not be a true negative test.");
            } catch (RuntimeException e) {
                if (e.getMessage().contains("not found")) {
                    // Expected - pet doesn't exist
                    TestLogger.info("Pet with ID {} does not exist (as expected for negative test)", id);
                } else {
                    throw e;
                }
            }
            
            // Create a pet object with the non-existent ID
            Pet pet = new Pet();
            pet.setId(id);
            pet.setName(newName != null ? newName : "TestPet");
            
            // Set category
            Pet.Category category = new Pet.Category();
            category.setId(1L);
            category.setName("Dog");
            pet.setCategory(category);
            
            // Set photo URLs
            List<String> photoUrlList = new ArrayList<>();
            photoUrlList.add("https://example.com/images/pet1.jpg");
            pet.setPhotoUrls(photoUrlList);
            
            // Set status
            pet.setStatus(newStatus != null ? newStatus : "available");
            
            // Convert to JSON
            String jsonBody = gson.toJson(pet);
            TestLogger.info("Request body: {}", jsonBody);
            TestReporter.addMessage("Request Body:");
            TestReporter.addMessage(jsonBody);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .contentType("application/json")
                    .body(pet)
                    .when()
                    .put("/pet");
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log response
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage(String.format("Response status: %d", statusCode));
            TestReporter.addMessage("Response body: " + responseBody);
            
            // Note: Petstore API may accept PUT request even for non-existent IDs (creates new pet)
            // Or it may return 404. We'll check the response.
            if (statusCode == 404) {
                TestReporter.reportStepSuccess("Update Pet Negative", 
                    "Negative test passed: Expected 404 Not Found for non-existent pet");
                TestReporter.addMessage("Negative test passed: API correctly returned 404 for non-existent pet");
            } else if (statusCode == 200) {
                // API might create the pet if it doesn't exist
                TestReporter.reportStepWarning("Update Pet Negative", 
                    "API created/updated pet with non-existent ID (Status: 200). This may be expected behavior.");
                Pet updatedPet = gson.fromJson(responseBody, Pet.class);
                TestReporter.addMessage("Pet was created/updated: ID=" + updatedPet.getId() + ", Name=" + updatedPet.getName());
            } else {
                TestReporter.reportStepWarning("Update Pet Negative", 
                    String.format("Unexpected status code: %d", statusCode));
            }
            
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        } catch (Exception e) {
            String errorMsg = String.format("Error in negative test: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Update Pet Negative", errorMsg);
        }
    }
    
    /**
     * Gets pet by ID for update operations (internal use)
     * @param petId Pet ID
     * @return Pet object
     */
    private Pet getPetByIdForUpdate(Long petId) {
        try {
            Response response = given()
                    .accept("application/json")
                    .when()
                    .get("/pet/{id}", petId);
            
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            
            if (statusCode == 200) {
                return gson.fromJson(responseBody, Pet.class);
            } else if (statusCode == 404) {
                throw new RuntimeException("Pet with ID " + petId + " not found. Cannot update non-existent pet.");
            } else {
                throw new RuntimeException("Failed to get pet for update. Status: " + statusCode + ", Response: " + responseBody);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error fetching pet for update: " + e.getMessage(), e);
        }
    }
    
    @Step("Delete pet with id <petId>")
    public void deletePetById(String petId) {
        try {
            Long id = Long.parseLong(petId);
            deletePetById(id);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        }
    }
    
    /**
     * Deletes a pet by ID
     * @param petId Pet ID to delete
     */
    private void deletePetById(Long petId) {
        TestLogger.info("Deleting pet with ID: {}", petId);
        TestReporter.reportStep("Delete Pet", "INFO", String.format("Deleting pet with ID: %d", petId));
        TestReporter.addMessage(String.format("Request: DELETE /pet/%d", petId));
        
        try {
            // First, try to get pet info before deletion (optional, for logging)
            Pet petBeforeDelete = null;
            try {
                petBeforeDelete = getPetByIdForUpdate(petId);
                TestLogger.info("Pet to be deleted - Name: {}, Status: {}", petBeforeDelete.getName(), petBeforeDelete.getStatus());
                TestReporter.addMessage(String.format("Pet to be deleted - Name: %s, Status: %s", petBeforeDelete.getName(), petBeforeDelete.getStatus()));
            } catch (Exception e) {
                TestLogger.warn("Could not fetch pet info before deletion: {}", e.getMessage());
            }
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .accept("application/json")
                    .when()
                    .delete("/pet/{id}", petId);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log and validate response time
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestReporter.addMessage(String.format("Response time: %d ms", responseTime));
            validateResponseTime(responseTime, "DELETE /pet/{id}");
            
            // Log and display response body
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage("Response Body:");
            TestReporter.addMessage(responseBody != null && !responseBody.isEmpty() ? responseBody : "(empty)");
            
            // Verify response (200 is success for DELETE)
            if (statusCode == 200) {
                String petName = petBeforeDelete != null ? petBeforeDelete.getName() : "Unknown";
                TestReporter.reportStepSuccess("Delete Pet", String.format("Pet deleted successfully (ID: %d)", petId));
                TestReporter.addMessage(String.format("Deleted pet - ID: %d, Name: %s", petId, petName));
                
                // Verify deletion by trying to get the pet
                verifyPetDeleted(petId);
            } else if (statusCode == 404) {
                String errorMsg = String.format("Pet with ID %d not found (404)", petId);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Delete Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            } else {
                String errorMsg = String.format("Failed to delete pet. Status: %d, Response: %s", statusCode, responseBody);
                TestLogger.error(errorMsg);
                TestReporter.reportStepFailure("Delete Pet", errorMsg);
                throw new RuntimeException(errorMsg);
            }
            
        } catch (Exception e) {
            String errorMsg = String.format("Error deleting pet: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Delete Pet", errorMsg);
            throw new RuntimeException(errorMsg, e);
        }
    }
    
    /**
     * Verifies that pet is deleted by trying to get it (should return 404)
     * @param petId Pet ID to verify
     */
    private void verifyPetDeleted(Long petId) {
        TestLogger.info("Verifying pet with ID {} is deleted", petId);
        
        try {
            // Measure response time for verification request
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .accept("application/json")
                    .when()
                    .get("/pet/{id}", petId);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            int statusCode = response.getStatusCode();
            TestLogger.info("Verification response time: {} ms", responseTime);
            TestLogger.info("Verification response status: {}", statusCode);
            
            // Pet should not be found (404)
            if (statusCode == 404) {
                TestLogger.info("Pet deletion verified: Pet not found (404)");
                TestReporter.addMessage("Deletion verified: Pet with ID " + petId + " not found in system (404)");
            } else {
                String warningMsg = String.format("Pet might still exist. Response status: %d", statusCode);
                TestLogger.warn(warningMsg);
                TestReporter.reportStepWarning("Delete Pet", warningMsg);
                TestReporter.addMessage("Response body: " + response.getBody().asString());
            }
        } catch (Exception e) {
            TestLogger.warn("Error verifying pet deletion: {}", e.getMessage());
            TestReporter.reportStepWarning("Delete Pet", "Error during deletion verification: " + e.getMessage());
        }
    }
    
    @Step("Try to delete pet with non-existent id <petId>")
    public void deletePetWithNonExistentId(String petId) {
        TestLogger.info("Attempting to delete pet with non-existent ID: {} (negative test)", petId);
        TestReporter.reportStep("Delete Pet Negative", "INFO", String.format("Attempting to delete pet with non-existent ID: %s", petId));
        
        try {
            Long id = Long.parseLong(petId);
            
            // Send request and measure response time using REST Assured
            long startTime = System.currentTimeMillis();
            Response response = given()
                    .accept("application/json")
                    .when()
                    .delete("/pet/{id}", id);
            long endTime = System.currentTimeMillis();
            long responseTime = endTime - startTime;
            
            // Log response
            int statusCode = response.getStatusCode();
            String responseBody = response.getBody().asString();
            TestLogger.info("Response status: {}", statusCode);
            TestLogger.info("Response time: {} ms", responseTime);
            TestLogger.info("Response body: {}", responseBody);
            TestReporter.addMessage(String.format("Response status: %d", statusCode));
            TestReporter.addMessage("Response body: " + (responseBody != null && !responseBody.isEmpty() ? responseBody : "(empty)"));
            
            // Verify that request failed with 404
            if (statusCode == 404) {
                TestReporter.reportStepSuccess("Delete Pet Negative", 
                    "Negative test passed: Expected 404 Not Found for non-existent pet");
                TestReporter.addMessage("Negative test passed: API correctly returned 404 for non-existent pet");
            } else if (statusCode == 200) {
                // Some APIs return 200 even if pet doesn't exist (idempotent delete)
                TestReporter.reportStepWarning("Delete Pet Negative", 
                    "API returned 200 for non-existent pet (idempotent delete behavior)");
                TestReporter.addMessage("Note: This may be expected behavior (idempotent delete)");
            } else {
                String errorMsg = String.format("Unexpected status code: %d (Expected 404)", statusCode);
                TestLogger.warn(errorMsg);
                TestReporter.reportStepWarning("Delete Pet Negative", errorMsg);
            }
            
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pet ID format: " + petId, e);
        } catch (Exception e) {
            String errorMsg = String.format("Error in negative test: %s", e.getMessage());
            TestLogger.error(errorMsg, e);
            TestReporter.reportStepFailure("Delete Pet Negative", errorMsg);
        }
    }
    
    /**
     * Validates response time against threshold
     * @param responseTime Response time in milliseconds
     * @param operation Operation name for logging
     */
    private void validateResponseTime(long responseTime, String operation) {
        if (responseTime > RESPONSE_TIME_THRESHOLD_MS) {
            String warningMsg = String.format(
                "Response time threshold exceeded for %s. Response time: %d ms, Threshold: %d ms",
                operation, responseTime, RESPONSE_TIME_THRESHOLD_MS
            );
            TestLogger.warn(warningMsg);
            TestReporter.reportStepWarning("Response Time", warningMsg);
            TestReporter.trackMetric(operation + "_response_time_ms", responseTime);
            TestReporter.trackMetric(operation + "_response_time_threshold_exceeded", true);
        } else {
            String successMsg = String.format(
                "Response time within threshold for %s. Response time: %d ms, Threshold: %d ms",
                operation, responseTime, RESPONSE_TIME_THRESHOLD_MS
            );
            TestLogger.info(successMsg);
            TestReporter.trackMetric(operation + "_response_time_ms", responseTime);
            TestReporter.trackMetric(operation + "_response_time_threshold_exceeded", false);
        }
    }
}

