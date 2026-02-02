package com.traffic.management;

/**
 * Calculates green signal timing based on traffic density
 */
public class SignalTimingCalculator {
    
    // Base timing for each density level (in seconds)
    private static final int LOW_TRAFFIC_TIME = 10;
    private static final int MEDIUM_TRAFFIC_TIME = 20;
    private static final int HIGH_TRAFFIC_TIME = 30;
    private static final int EMERGENCY_EXTENSION = 20; // Additional time for emergency
    
    /**
     * Calculates green signal time based on traffic density
     * @param density Traffic density level
     * @param isEmergency Whether emergency priority is active
     * @return Green signal time in seconds
     */
    public int calculateGreenTime(TrafficDensity density, boolean isEmergency) {
        int baseTime;
        
        switch (density) {
            case LOW:
                baseTime = LOW_TRAFFIC_TIME;
                break;
            case MEDIUM:
                baseTime = MEDIUM_TRAFFIC_TIME;
                break;
            case HIGH:
                baseTime = HIGH_TRAFFIC_TIME;
                break;
            case EMERGENCY:
                baseTime = HIGH_TRAFFIC_TIME;
                break;
            default:
                baseTime = LOW_TRAFFIC_TIME;
        }
        
        // Add emergency extension if emergency is detected
        if (isEmergency || density == TrafficDensity.EMERGENCY) {
            baseTime += EMERGENCY_EXTENSION;
        }
        
        return baseTime;
    }
}

