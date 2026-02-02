package com.traffic.management.service;

import com.traffic.management.*;
import com.traffic.management.model.RoadInfo;
import com.traffic.management.model.TrafficStatus;
import com.traffic.management.util.OpenCVHelper;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for traffic management operations
 */
@Service
public class TrafficManagementService {
    
    private VehicleDetector vehicleDetector;
    private TrafficDensityAnalyzer densityAnalyzer;
    private SignalTimingCalculator timingCalculator;
    private JunctionController junctionController;
    private EmergencyPriorityHandler emergencyHandler;
    
    private boolean initialized = false;
    private static final int CAMERA_INDEX = 0;
    
    // For simulation: track road counts
    private int[] simulatedRoadCounts = new int[4];
    private long lastUpdateTime = 0;
    private int frameCounter = 0;
    
    @PostConstruct
    public void initialize() {
        try {
            // Load OpenCV native library if available
            if (OpenCVHelper.isOpenCVAvailable()) {
                try {
                    OpenCVHelper.loadLibrary();
                } catch (Exception e) {
                    System.err.println("Warning: Could not load OpenCV native library: " + e.getMessage());
                }
            } else {
                System.out.println("OpenCV not available - running in simulated mode");
            }
            
            // Initialize components
            vehicleDetector = new VehicleDetector();
            densityAnalyzer = new TrafficDensityAnalyzer();
            timingCalculator = new SignalTimingCalculator();
            junctionController = new JunctionController();
            emergencyHandler = new EmergencyPriorityHandler();
            
            // Initialize vehicle detector with camera (if OpenCV available)
            if (OpenCVHelper.isOpenCVAvailable() && vehicleDetector.initialize(CAMERA_INDEX)) {
                initialized = true;
                lastUpdateTime = System.currentTimeMillis();
                System.out.println("Traffic Management Service initialized successfully!");
            } else {
                initialized = false;
                lastUpdateTime = System.currentTimeMillis();
                System.out.println("Running in simulated mode - camera features disabled");
            }
            
        } catch (Exception e) {
            System.err.println("Error initializing TrafficManagementService: " + e.getMessage());
            e.printStackTrace();
            initialized = false;
        }
    }
    
    @PreDestroy
    public void cleanup() {
        if (vehicleDetector != null) {
            vehicleDetector.release();
        }
    }
    
    /**
     * Processes a frame and updates traffic status
     * @return TrafficStatus with current state
     */
    public TrafficStatus processAndGetStatus() {
        if (!initialized) {
            // Return simulated data if not initialized
            return getSimulatedStatus();
        }
        
        try {
            // Capture frame from camera (returns Object/Mat via reflection)
            Object frame = vehicleDetector.captureFrame();
            
            if (frame != null && !isMatEmpty(frame)) {
                // Detect vehicles in current frame
                int vehicleCount = vehicleDetector.detectVehicles(frame);
                
                // Update road counts every 2 seconds (simulate 4 roads)
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastUpdateTime > 2000) {
                    int roadIndex = frameCounter % 4;
                    simulatedRoadCounts[roadIndex] = vehicleCount;
                    
                    // Simulate other roads with variations
                    for (int i = 0; i < 4; i++) {
                        if (i != roadIndex) {
                            simulatedRoadCounts[i] = Math.max(0, vehicleCount + 
                                (int)(Math.random() * 10 - 5));
                        }
                    }
                    
                    // Update junction controller
                    junctionController.updateAllRoadCounts(simulatedRoadCounts);
                    
                    // Select green road
                    int selectedRoad = junctionController.selectGreenRoad();
                    
                    // Analyze density
                    TrafficDensity density = densityAnalyzer.analyzeDensity(
                        simulatedRoadCounts[selectedRoad]);
                    
                    // Check for emergency
                    emergencyHandler.checkEmergency(density);
                    boolean isEmergencyActive = emergencyHandler.isEmergencyActive();
                    
                    // Calculate green signal time
                    int greenTime = timingCalculator.calculateGreenTime(density, isEmergencyActive);
                    
                    // Set green road and timing
                    junctionController.setGreenRoad(selectedRoad, greenTime);
                    
                    lastUpdateTime = currentTime;
                    frameCounter++;
                }
            }
            
            return getCurrentStatus();
            
        } catch (Exception e) {
            System.err.println("Error processing frame: " + e.getMessage());
            return getCurrentStatus();
        }
    }
    
    /**
     * Gets current traffic status
     */
    public TrafficStatus getCurrentStatus() {
        int currentGreenRoad = junctionController.getCurrentGreenRoad();
        int remainingTime = junctionController.getRemainingTime();
        boolean emergencyActive = emergencyHandler.isEmergencyActive();
        int[] roadCounts = junctionController.getAllRoadCounts();
        
        // Analyze densities for all roads
        TrafficDensity[] densities = new TrafficDensity[4];
        for (int i = 0; i < 4; i++) {
            densities[i] = densityAnalyzer.analyzeDensity(roadCounts[i]);
        }
        
        TrafficStatus status = new TrafficStatus(roadCounts, densities, 
                                                currentGreenRoad, remainingTime, emergencyActive);
        status.setStatusMessage("System Running");
        
        return status;
    }
    
    /**
     * Gets simulated status when camera is not available
     */
    private TrafficStatus getSimulatedStatus() {
        // Generate simulated data
        int[] counts = new int[4];
        TrafficDensity[] densities = new TrafficDensity[4];
        
        for (int i = 0; i < 4; i++) {
            counts[i] = (int)(Math.random() * 20);
            densities[i] = densityAnalyzer.analyzeDensity(counts[i]);
        }
        
        int maxIndex = 0;
        for (int i = 1; i < 4; i++) {
            if (counts[i] > counts[maxIndex]) {
                maxIndex = i;
            }
        }
        
        TrafficStatus status = new TrafficStatus(counts, densities, maxIndex, 15, false);
        status.setStatusMessage("Simulated Mode - Camera Not Available");
        
        return status;
    }
    
    /**
     * Gets detailed information for all roads
     */
    public List<RoadInfo> getAllRoadsInfo() {
        TrafficStatus status = getCurrentStatus();
        List<RoadInfo> roads = new ArrayList<>();
        
        for (int i = 0; i < 4; i++) {
            RoadInfo road = new RoadInfo(
                i + 1,
                status.getRoadVehicleCounts()[i],
                status.getDensities()[i],
                i == status.getCurrentGreenRoad(),
                i == status.getCurrentGreenRoad() ? status.getRemainingTime() : 0
            );
            roads.add(road);
        }
        
        return roads;
    }
    
    /**
     * Checks if service is initialized
     */
    public boolean isInitialized() {
        return initialized;
    }
    
    /**
     * Gets current vehicle count from camera
     */
    public int getCurrentVehicleCount() {
        if (!initialized || vehicleDetector == null) {
            return 0;
        }
        
        Object frame = vehicleDetector.captureFrame();
        if (frame != null && !isMatEmpty(frame)) {
            return vehicleDetector.detectVehicles(frame);
        }
        
        return 0;
    }
    
    /**
     * Check if Mat is empty using reflection
     */
    private boolean isMatEmpty(Object mat) {
        if (mat == null || !OpenCVHelper.isOpenCVAvailable()) {
            return true;
        }
        try {
            Method emptyMethod = OpenCVHelper.getMatClass().getMethod("empty");
            return (Boolean) emptyMethod.invoke(mat);
        } catch (Exception e) {
            return true;
        }
    }
}
