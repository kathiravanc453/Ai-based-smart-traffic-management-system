package com.traffic.management.model;

import com.traffic.management.TrafficDensity;

/**
 * Data Transfer Object for traffic status information
 */
public class TrafficStatus {
    private int[] roadVehicleCounts;
    private TrafficDensity[] densities;
    private int currentGreenRoad;
    private int remainingTime;
    private boolean emergencyActive;
    private String statusMessage;
    
    public TrafficStatus() {
    }
    
    public TrafficStatus(int[] roadVehicleCounts, TrafficDensity[] densities, 
                        int currentGreenRoad, int remainingTime, boolean emergencyActive) {
        this.roadVehicleCounts = roadVehicleCounts;
        this.densities = densities;
        this.currentGreenRoad = currentGreenRoad;
        this.remainingTime = remainingTime;
        this.emergencyActive = emergencyActive;
    }
    
    // Getters and Setters
    public int[] getRoadVehicleCounts() {
        return roadVehicleCounts;
    }
    
    public void setRoadVehicleCounts(int[] roadVehicleCounts) {
        this.roadVehicleCounts = roadVehicleCounts;
    }
    
    public TrafficDensity[] getDensities() {
        return densities;
    }
    
    public void setDensities(TrafficDensity[] densities) {
        this.densities = densities;
    }
    
    public int getCurrentGreenRoad() {
        return currentGreenRoad;
    }
    
    public void setCurrentGreenRoad(int currentGreenRoad) {
        this.currentGreenRoad = currentGreenRoad;
    }
    
    public int getRemainingTime() {
        return remainingTime;
    }
    
    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }
    
    public boolean isEmergencyActive() {
        return emergencyActive;
    }
    
    public void setEmergencyActive(boolean emergencyActive) {
        this.emergencyActive = emergencyActive;
    }
    
    public String getStatusMessage() {
        return statusMessage;
    }
    
    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}

