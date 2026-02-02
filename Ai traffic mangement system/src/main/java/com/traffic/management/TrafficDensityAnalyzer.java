package com.traffic.management;

/**
 * Analyzes traffic density based on vehicle count
 */
public class TrafficDensityAnalyzer {
    
    // Thresholds for traffic density classification
    private static final int LOW_THRESHOLD = 5;
    private static final int MEDIUM_THRESHOLD = 15;
    private static final int HIGH_THRESHOLD = 25;
    
    /**
     * Classifies traffic density based on vehicle count
     * @param vehicleCount Number of vehicles detected
     * @return TrafficDensity level (LOW, MEDIUM, HIGH, or EMERGENCY)
     */
    public TrafficDensity analyzeDensity(int vehicleCount) {
        if (vehicleCount <= LOW_THRESHOLD) {
            return TrafficDensity.LOW;
        } else if (vehicleCount <= MEDIUM_THRESHOLD) {
            return TrafficDensity.MEDIUM;
        } else if (vehicleCount <= HIGH_THRESHOLD) {
            return TrafficDensity.HIGH;
        } else {
            return TrafficDensity.EMERGENCY;
        }
    }
    
    /**
     * Gets the string representation of traffic density
     * @param density TrafficDensity enum value
     * @return String representation
     */
    public String getDensityString(TrafficDensity density) {
        return density.toString();
    }
}

