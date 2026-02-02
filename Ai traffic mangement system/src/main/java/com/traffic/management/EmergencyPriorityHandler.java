package com.traffic.management;

/**
 * Handles emergency priority logic for traffic management
 */
public class EmergencyPriorityHandler {
    
    private boolean emergencyActive = false;
    private long emergencyStartTime = 0;
    private int emergencyDuration = 0;
    
    /**
     * Checks if emergency priority should be activated based on traffic density
     * @param density Current traffic density
     * @return true if emergency should be activated
     */
    public boolean checkEmergency(TrafficDensity density) {
        if (density == TrafficDensity.EMERGENCY && !emergencyActive) {
            activateEmergency();
            return true;
        }
        return false;
    }
    
    /**
     * Activates emergency priority mode
     */
    public void activateEmergency() {
        emergencyActive = true;
        emergencyStartTime = System.currentTimeMillis();
        emergencyDuration = 20000; // 20 seconds emergency period
    }
    
    /**
     * Checks if emergency is currently active
     * @return true if emergency is active
     */
    public boolean isEmergencyActive() {
        if (emergencyActive) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - emergencyStartTime > emergencyDuration) {
                emergencyActive = false;
                return false;
            }
            return true;
        }
        return false;
    }
    
    /**
     * Resets emergency state
     */
    public void resetEmergency() {
        emergencyActive = false;
        emergencyStartTime = 0;
        emergencyDuration = 0;
    }
}

