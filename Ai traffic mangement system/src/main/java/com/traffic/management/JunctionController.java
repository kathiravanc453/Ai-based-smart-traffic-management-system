package com.traffic.management;

/**
 * Controls a 4-road junction by managing traffic signal priorities
 */
public class JunctionController {
    
    private int[] roadVehicleCounts = new int[4]; // Counts for 4 roads
    private int currentGreenRoad = 0; // Currently active road (0-3)
    private long roadStartTime = 0;
    private int currentGreenTime = 0;
    private int roadRotationCounter = 0;
    
    /**
     * Updates vehicle count for a specific road
     * @param roadIndex Road index (0-3)
     * @param vehicleCount Number of vehicles detected
     */
    public void updateRoadCount(int roadIndex, int vehicleCount) {
        if (roadIndex >= 0 && roadIndex < 4) {
            roadVehicleCounts[roadIndex] = vehicleCount;
        }
    }
    
    /**
     * Updates vehicle counts for all 4 roads
     * @param counts Array of 4 vehicle counts
     */
    public void updateAllRoadCounts(int[] counts) {
        if (counts != null && counts.length == 4) {
            System.arraycopy(counts, 0, roadVehicleCounts, 0, 4);
        }
    }
    
    /**
     * Determines which road should have green signal based on traffic density
     * @return Road index (0-3) that should have green signal
     */
    public int selectGreenRoad() {
        int maxCount = -1;
        int selectedRoad = currentGreenRoad;
        
        // Find road with highest vehicle count
        for (int i = 0; i < 4; i++) {
            if (roadVehicleCounts[i] > maxCount) {
                maxCount = roadVehicleCounts[i];
                selectedRoad = i;
            }
        }
        
        // If multiple roads have same count, use rotation
        if (maxCount == 0) {
            // No traffic, rotate normally
            selectedRoad = roadRotationCounter % 4;
            roadRotationCounter++;
        } else {
            // Check for ties - prefer current road if tied
            int tieCount = 0;
            for (int i = 0; i < 4; i++) {
                if (roadVehicleCounts[i] == maxCount) {
                    tieCount++;
                }
            }
            
            if (tieCount > 1) {
                // Multiple roads tied - check if current road is one of them
                boolean currentRoadInTie = false;
                for (int i = 0; i < 4; i++) {
                    if (i == currentGreenRoad && roadVehicleCounts[i] == maxCount) {
                        currentRoadInTie = true;
                        break;
                    }
                }
                
                if (!currentRoadInTie) {
                    // Current road not in tie, switch to first tied road
                    for (int i = 0; i < 4; i++) {
                        if (roadVehicleCounts[i] == maxCount) {
                            selectedRoad = i;
                            break;
                        }
                    }
                } else {
                    // Keep current road if it's in the tie
                    selectedRoad = currentGreenRoad;
                }
            }
        }
        
        return selectedRoad;
    }
    
    /**
     * Sets the current green road and timing
     * @param roadIndex Road index (0-3)
     * @param greenTime Green signal duration in seconds
     */
    public void setGreenRoad(int roadIndex, int greenTime) {
        if (roadIndex != currentGreenRoad) {
            currentGreenRoad = roadIndex;
            roadStartTime = System.currentTimeMillis();
        }
        currentGreenTime = greenTime;
    }
    
    /**
     * Gets the currently active green road
     * @return Road index (0-3)
     */
    public int getCurrentGreenRoad() {
        return currentGreenRoad;
    }
    
    /**
     * Gets remaining time for current green signal
     * @return Remaining time in seconds
     */
    public int getRemainingTime() {
        if (roadStartTime == 0) {
            return currentGreenTime;
        }
        
        long elapsed = (System.currentTimeMillis() - roadStartTime) / 1000;
        int remaining = currentGreenTime - (int) elapsed;
        return Math.max(0, remaining);
    }
    
    /**
     * Checks if current green signal time has expired
     * @return true if time has expired
     */
    public boolean hasGreenTimeExpired() {
        return getRemainingTime() <= 0;
    }
    
    /**
     * Gets vehicle count for a specific road
     * @param roadIndex Road index (0-3)
     * @return Vehicle count
     */
    public int getRoadCount(int roadIndex) {
        if (roadIndex >= 0 && roadIndex < 4) {
            return roadVehicleCounts[roadIndex];
        }
        return 0;
    }
    
    /**
     * Gets all road vehicle counts
     * @return Array of 4 vehicle counts
     */
    public int[] getAllRoadCounts() {
        return roadVehicleCounts.clone();
    }
    
    /**
     * Resets the junction controller
     */
    public void reset() {
        for (int i = 0; i < 4; i++) {
            roadVehicleCounts[i] = 0;
        }
        currentGreenRoad = 0;
        roadStartTime = 0;
        currentGreenTime = 0;
        roadRotationCounter = 0;
    }
}

