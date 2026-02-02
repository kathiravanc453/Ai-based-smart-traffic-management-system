package com.traffic.management;

import com.traffic.management.util.OpenCVHelper;

import java.lang.reflect.Method;

/**
 * Main class for AI Traffic Management System
 * Integrates vehicle detection, traffic analysis, and signal control
 */
public class TrafficManagementSystem {
    
    private VehicleDetector vehicleDetector;
    private TrafficDensityAnalyzer densityAnalyzer;
    private SignalTimingCalculator timingCalculator;
    private JunctionController junctionController;
    private EmergencyPriorityHandler emergencyHandler;
    private DisplayManager displayManager;
    
    private boolean running = false;
    private static final int CAMERA_INDEX = 0;
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        TrafficManagementSystem system = new TrafficManagementSystem();
        system.start();
    }
    
    /**
     * Initializes the traffic management system
     */
    public boolean initialize() {
        try {
            // Load OpenCV native library
            System.out.println("Loading OpenCV native library...");
            if (OpenCVHelper.isOpenCVAvailable()) {
                OpenCVHelper.loadLibrary();
                try {
                    String version = (String) OpenCVHelper.getCoreClass().getField("VERSION").get(null);
                    System.out.println("OpenCV loaded successfully. Version: " + version);
                } catch (Exception e) {
                    System.out.println("OpenCV loaded successfully.");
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
            displayManager = new DisplayManager();
            
            // Initialize vehicle detector with camera
            System.out.println("Initializing camera...");
            if (!vehicleDetector.initialize(CAMERA_INDEX)) {
                System.err.println("Failed to initialize camera. Please check camera connection.");
                return false;
            }
            
            System.out.println("Traffic Management System initialized successfully!");
            return true;
            
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Error loading OpenCV native library: " + e.getMessage());
            System.err.println("Please ensure OpenCV native libraries are in your system PATH or library path.");
            System.err.println("For Windows: Add OpenCV\\build\\java\\x64 to PATH");
            System.err.println("For Linux: Install libopencv_java.so");
            System.err.println("For macOS: Install libopencv_java.dylib");
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("Error initializing system: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Starts the main processing loop
     */
    public void start() {
        if (!initialize()) {
            System.err.println("Initialization failed. Exiting...");
            return;
        }
        
        // Add shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutdown signal received...");
            running = false;
            cleanup();
        }));
        
        running = true;
        System.out.println("Starting traffic management system...");
        System.out.println("Press 'q' to quit");
        
        // For simulation: we'll use the same camera feed but simulate 4 roads
        // In a real system, you would have 4 cameras or 4 detection zones
        int[] simulatedRoadCounts = new int[4];
        long lastUpdateTime = System.currentTimeMillis();
        int frameCounter = 0;
        
        try {
            while (running) {
                // Capture frame from camera
                Object frame = vehicleDetector.captureFrame();
                
                if (frame == null || (OpenCVHelper.isOpenCVAvailable() && OpenCVHelper.matEmpty(frame))) {
                    System.err.println("Failed to capture frame. Skipping...");
                    Thread.sleep(100);
                    continue;
                }
                
                // Detect vehicles in current frame
                int vehicleCount = vehicleDetector.detectVehicles(frame);
                
                // Simulate 4 roads by rotating detection or using different zones
                // For demonstration, we'll use time-based rotation to simulate different roads
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastUpdateTime > 2000) { // Update every 2 seconds
                    // Rotate which road gets the current count (simulation)
                    int roadIndex = frameCounter % 4;
                    simulatedRoadCounts[roadIndex] = vehicleCount;
                    
                    // Simulate other roads with variations
                    for (int i = 0; i < 4; i++) {
                        if (i != roadIndex) {
                            // Simulate other roads with random variations
                            simulatedRoadCounts[i] = Math.max(0, vehicleCount + 
                                (int)(Math.random() * 10 - 5)); // -5 to +5 variation
                        }
                    }
                    
                    // Update junction controller with all road counts
                    junctionController.updateAllRoadCounts(simulatedRoadCounts);
                    
                    // Select green road based on traffic density
                    int selectedRoad = junctionController.selectGreenRoad();
                    
                    // Analyze density for selected road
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
                
                // Get current state for display
                int currentGreenRoad = junctionController.getCurrentGreenRoad();
                int remainingTime = junctionController.getRemainingTime();
                boolean emergencyActive = emergencyHandler.isEmergencyActive();
                int[] roadCounts = junctionController.getAllRoadCounts();
                
                // Analyze densities for all roads
                TrafficDensity[] densities = new TrafficDensity[4];
                for (int i = 0; i < 4; i++) {
                    densities[i] = densityAnalyzer.analyzeDensity(roadCounts[i]);
                }
                
                // Draw overlay on frame (if OpenCV available)
                if (OpenCVHelper.isOpenCVAvailable() && frame != null) {
                    try {
                        displayManager.drawOverlay(frame, roadCounts, densities, 
                                                 currentGreenRoad, remainingTime, emergencyActive);
                        
                        // Display frame using reflection
                        Class<?> highGuiClass = Class.forName("org.opencv.highgui.HighGui");
                        Method imshowMethod = highGuiClass.getMethod("imshow", String.class, OpenCVHelper.getMatClass());
                        imshowMethod.invoke(null, "AI Traffic Management System", frame);
                        
                        // Check for exit key
                        Method waitKeyMethod = highGuiClass.getMethod("waitKey", int.class);
                        int key = (Integer) waitKeyMethod.invoke(null, 1) & 0xFF;
                        if (key == 'q' || key == 'Q' || key == 27) { // 'q' or ESC
                            running = false;
                            break;
                        }
                    } catch (Exception e) {
                        // If display fails, just continue
                        System.err.println("Display error: " + e.getMessage());
                    }
                } else {
                    // Print status to console if no GUI
                    System.out.println("Road " + (currentGreenRoad + 1) + " active, Time: " + remainingTime + "s");
                }
                
                // Small delay to prevent excessive CPU usage
                Thread.sleep(30); // ~33 FPS
            }
            
        } catch (InterruptedException e) {
            System.out.println("Processing interrupted");
        } catch (Exception e) {
            System.err.println("Error in main loop: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanup();
        }
    }
    
    /**
     * Cleans up resources
     */
    private void cleanup() {
        System.out.println("Cleaning up resources...");
        
        if (vehicleDetector != null) {
            vehicleDetector.release();
        }
        
        if (OpenCVHelper.isOpenCVAvailable()) {
            try {
                Class<?> highGuiClass = Class.forName("org.opencv.highgui.HighGui");
                Method destroyAllWindowsMethod = highGuiClass.getMethod("destroyAllWindows");
                destroyAllWindowsMethod.invoke(null);
            } catch (Exception e) {
                // Ignore
            }
        }
        System.out.println("Cleanup complete. Exiting...");
    }
}

