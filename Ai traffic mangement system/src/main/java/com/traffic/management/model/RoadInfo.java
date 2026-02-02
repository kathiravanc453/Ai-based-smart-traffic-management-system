package com.traffic.management.model;

import com.traffic.management.TrafficDensity;

/**
 * Information about a single road
 */
public class RoadInfo {
    private int roadNumber;
    private int vehicleCount;
    private TrafficDensity density;
    private boolean isGreen;
    private int greenTimeRemaining;
    
    public RoadInfo() {
    }
    
    public RoadInfo(int roadNumber, int vehicleCount, TrafficDensity density, 
                   boolean isGreen, int greenTimeRemaining) {
        this.roadNumber = roadNumber;
        this.vehicleCount = vehicleCount;
        this.density = density;
        this.isGreen = isGreen;
        this.greenTimeRemaining = greenTimeRemaining;
    }
    
    // Getters and Setters
    public int getRoadNumber() {
        return roadNumber;
    }
    
    public void setRoadNumber(int roadNumber) {
        this.roadNumber = roadNumber;
    }
    
    public int getVehicleCount() {
        return vehicleCount;
    }
    
    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
    }
    
    public TrafficDensity getDensity() {
        return density;
    }
    
    public void setDensity(TrafficDensity density) {
        this.density = density;
    }
    
    public boolean isGreen() {
        return isGreen;
    }
    
    public void setGreen(boolean green) {
        isGreen = green;
    }
    
    public int getGreenTimeRemaining() {
        return greenTimeRemaining;
    }
    
    public void setGreenTimeRemaining(int greenTimeRemaining) {
        this.greenTimeRemaining = greenTimeRemaining;
    }
}

