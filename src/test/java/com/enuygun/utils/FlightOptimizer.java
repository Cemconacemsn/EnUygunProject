package com.enuygun.utils;

import com.enuygun.model.Flight;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for finding optimal flights based on cost and other criteria
 */
public class FlightOptimizer {
    
    private FlightOptimizer() {
        // Utility class - prevent instantiation
    }
    
    /**
     * Find the cheapest flight from a list of flights
     * 
     * @param flights List of flights
     * @return Cheapest flight, or null if list is empty
     */
    public static Flight findCheapestFlight(List<Flight> flights) {
        if (flights == null || flights.isEmpty()) {
            return null;
        }
        
        return flights.stream()
                .min(Comparator.comparingDouble(Flight::getPrice))
                .orElse(null);
    }
    
    /**
     * Find the cheapest direct flight
     * 
     * @param flights List of flights
     * @return Cheapest direct flight, or null if no direct flights found
     */
    public static Flight findCheapestDirectFlight(List<Flight> flights) {
        if (flights == null || flights.isEmpty()) {
            return null;
        }
        
        return flights.stream()
                .filter(Flight::isDirect)
                .min(Comparator.comparingDouble(Flight::getPrice))
                .orElse(null);
    }
    
    /**
     * Find top N cheapest flights
     * 
     * @param flights List of flights
     * @param n Number of flights to return
     * @return List of N cheapest flights, sorted by price
     */
    public static List<Flight> findTopCheapestFlights(List<Flight> flights, int n) {
        if (flights == null || flights.isEmpty()) {
            return new ArrayList<>();
        }
        
        return flights.stream()
                .sorted(Comparator.comparingDouble(Flight::getPrice))
                .limit(n)
                .collect(Collectors.toList());
    }
    
    /**
     * Find optimal flight based on multiple criteria with weights
     * Criteria: price, direct flight preference, connection count
     * 
     * @param flights List of flights
     * @param priceWeight Weight for price (0.0 to 1.0)
     * @param directFlightBonus Bonus score for direct flights (0.0 to 100.0)
     * @param maxConnections Maximum number of connections allowed
     * @return Optimal flight
     */
    public static Flight findOptimalFlight(List<Flight> flights, 
                                          double priceWeight, 
                                          double directFlightBonus,
                                          int maxConnections) {
        if (flights == null || flights.isEmpty()) {
            return null;
        }
        
        // Normalize prices (0-1 scale, where 0 is cheapest)
        double minPrice = flights.stream()
                .mapToDouble(Flight::getPrice)
                .min()
                .orElse(0.0);
        
        double maxPrice = flights.stream()
                .mapToDouble(Flight::getPrice)
                .max()
                .orElse(1.0);
        
        double priceRange = maxPrice - minPrice;
        if (priceRange == 0) {
            priceRange = 1.0; // Avoid division by zero
        }
        
        // Filter flights by max connections
        List<Flight> filteredFlights = flights.stream()
                .filter(f -> f.getConnectionCount() <= maxConnections)
                .collect(Collectors.toList());
        
        if (filteredFlights.isEmpty()) {
            // If no flights meet connection criteria, use all flights
            filteredFlights = flights;
        }
        
        // Calculate scores for each flight
        Map<Flight, Double> scores = new HashMap<>();
        
        for (Flight flight : filteredFlights) {
            double score = 0.0;
            
            // Price score (lower price = higher score)
            double normalizedPrice = (flight.getPrice() - minPrice) / priceRange;
            score += (1.0 - normalizedPrice) * priceWeight * 100.0;
            
            // Direct flight bonus
            if (flight.isDirect()) {
                score += directFlightBonus;
            }
            
            // Connection penalty (fewer connections = higher score)
            if (flight.getConnectionCount() >= 0) {
                score -= flight.getConnectionCount() * 10.0; // Penalty per connection
            }
            
            scores.put(flight, score);
        }
        
        // Return flight with highest score
        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
    
    /**
     * Find optimal flights with default criteria:
     * - Price weight: 0.7
     * - Direct flight bonus: 30.0
     * - Max connections: 2
     * 
     * @param flights List of flights
     * @return Optimal flight
     */
    public static Flight findOptimalFlight(List<Flight> flights) {
        return findOptimalFlight(flights, 0.7, 30.0, 2);
    }
    
    /**
     * Find flights by airline
     * 
     * @param flights List of flights
     * @param airlineName Airline name
     * @return List of flights for the specified airline
     */
    public static List<Flight> findFlightsByAirline(List<Flight> flights, String airlineName) {
        if (flights == null || flights.isEmpty() || airlineName == null) {
            return new ArrayList<>();
        }
        
        return flights.stream()
                .filter(f -> f.getAirlineName() != null && 
                            f.getAirlineName().equalsIgnoreCase(airlineName))
                .collect(Collectors.toList());
    }
    
    /**
     * Find flights within price range
     * 
     * @param flights List of flights
     * @param minPrice Minimum price
     * @param maxPrice Maximum price
     * @return List of flights within price range
     */
    public static List<Flight> findFlightsInPriceRange(List<Flight> flights, 
                                                       double minPrice, 
                                                       double maxPrice) {
        if (flights == null || flights.isEmpty()) {
            return new ArrayList<>();
        }
        
        return flights.stream()
                .filter(f -> f.getPrice() >= minPrice && f.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }
    
    /**
     * Get price statistics for flights
     * 
     * @param flights List of flights
     * @return Map with statistics (min, max, average, median)
     */
    public static Map<String, Double> getPriceStatistics(List<Flight> flights) {
        Map<String, Double> stats = new HashMap<>();
        
        if (flights == null || flights.isEmpty()) {
            return stats;
        }
        
        List<Double> prices = flights.stream()
                .mapToDouble(Flight::getPrice)
                .sorted()
                .boxed()
                .collect(Collectors.toList());
        
        if (prices.isEmpty()) {
            return stats;
        }
        
        stats.put("min", prices.get(0));
        stats.put("max", prices.get(prices.size() - 1));
        stats.put("average", prices.stream().mapToDouble(Double::doubleValue).average().orElse(0.0));
        
        // Calculate median
        int size = prices.size();
        if (size % 2 == 0) {
            stats.put("median", (prices.get(size / 2 - 1) + prices.get(size / 2)) / 2.0);
        } else {
            stats.put("median", prices.get(size / 2));
        }
        
        return stats;
    }
    
    /**
     * Compare two flight search results
     * 
     * @param flights1 First flight list
     * @param flights2 Second flight list
     * @return Comparison result map
     */
    public static Map<String, Object> compareFlightResults(List<Flight> flights1, 
                                                           List<Flight> flights2) {
        Map<String, Object> comparison = new HashMap<>();
        
        Flight cheapest1 = findCheapestFlight(flights1);
        Flight cheapest2 = findCheapestFlight(flights2);
        
        Flight optimal1 = findOptimalFlight(flights1);
        Flight optimal2 = findOptimalFlight(flights2);
        
        Map<String, Double> stats1 = getPriceStatistics(flights1);
        Map<String, Double> stats2 = getPriceStatistics(flights2);
        
        comparison.put("result1_count", flights1 != null ? flights1.size() : 0);
        comparison.put("result2_count", flights2 != null ? flights2.size() : 0);
        
        comparison.put("result1_cheapest_price", cheapest1 != null ? cheapest1.getPrice() : 0.0);
        comparison.put("result2_cheapest_price", cheapest2 != null ? cheapest2.getPrice() : 0.0);
        
        comparison.put("result1_optimal_price", optimal1 != null ? optimal1.getPrice() : 0.0);
        comparison.put("result2_optimal_price", optimal2 != null ? optimal2.getPrice() : 0.0);
        
        comparison.put("result1_price_stats", stats1);
        comparison.put("result2_price_stats", stats2);
        
        // Calculate price difference
        if (cheapest1 != null && cheapest2 != null) {
            double priceDiff = cheapest2.getPrice() - cheapest1.getPrice();
            comparison.put("price_difference", priceDiff);
            comparison.put("price_difference_percent", 
                          (priceDiff / cheapest1.getPrice()) * 100.0);
        }
        
        return comparison;
    }
}


