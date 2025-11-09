package com.enuygun.model;

import java.util.Objects;

/**
 * Flight model representing flight information
 */
public class Flight {
    private String departureTime;
    private String arrivalTime;
    private String airlineName;
    private double price;
    private String duration;
    private String connectionInfo;
    private String origin;
    private String destination;
    private String searchDate;
    private boolean isDirect;
    private int connectionCount;
    
    public Flight() {
    }
    
    public Flight(String departureTime, String arrivalTime, String airlineName, 
                  double price, String duration, String connectionInfo) {
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.airlineName = airlineName;
        this.price = price;
        this.duration = duration;
        this.connectionInfo = connectionInfo;
        this.isDirect = connectionInfo != null && 
                       (connectionInfo.equalsIgnoreCase("Direkt") || 
                        connectionInfo.equalsIgnoreCase("Direct"));
        this.connectionCount = parseConnectionCount(connectionInfo);
    }
    
    private int parseConnectionCount(String connectionInfo) {
        if (connectionInfo == null || connectionInfo.trim().isEmpty()) {
            return 0;
        }
        
        if (connectionInfo.equalsIgnoreCase("Direkt") || 
            connectionInfo.equalsIgnoreCase("Direct")) {
            return 0;
        }
        
        try {
            // Try to extract number from "1 Aktarma", "2 Aktarma", etc.
            String[] parts = connectionInfo.split("\\s+");
            for (String part : parts) {
                try {
                    return Integer.parseInt(part);
                } catch (NumberFormatException e) {
                    // Continue
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        
        return -1; // Unknown
    }
    
    public String getDepartureTime() {
        return departureTime;
    }
    
    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }
    
    public String getArrivalTime() {
        return arrivalTime;
    }
    
    public void setArrivalTime(String arrivalTime) {
        this.arrivalTime = arrivalTime;
    }
    
    public String getAirlineName() {
        return airlineName;
    }
    
    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getDuration() {
        return duration;
    }
    
    public void setDuration(String duration) {
        this.duration = duration;
    }
    
    public String getConnectionInfo() {
        return connectionInfo;
    }
    
    public void setConnectionInfo(String connectionInfo) {
        this.connectionInfo = connectionInfo;
        this.isDirect = connectionInfo != null && 
                       (connectionInfo.equalsIgnoreCase("Direkt") || 
                        connectionInfo.equalsIgnoreCase("Direct"));
        this.connectionCount = parseConnectionCount(connectionInfo);
    }
    
    public String getOrigin() {
        return origin;
    }
    
    public void setOrigin(String origin) {
        this.origin = origin;
    }
    
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public String getSearchDate() {
        return searchDate;
    }
    
    public void setSearchDate(String searchDate) {
        this.searchDate = searchDate;
    }
    
    public boolean isDirect() {
        return isDirect;
    }
    
    public int getConnectionCount() {
        return connectionCount;
    }
    
    @Override
    public String toString() {
        return String.format("Flight{airline='%s', price=%.2f, departure='%s', arrival='%s', connection='%s'}", 
                           airlineName, price, departureTime, arrivalTime, connectionInfo);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Double.compare(flight.price, price) == 0 &&
               Objects.equals(departureTime, flight.departureTime) &&
               Objects.equals(arrivalTime, flight.arrivalTime) &&
               Objects.equals(airlineName, flight.airlineName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(departureTime, arrivalTime, airlineName, price);
    }
}


