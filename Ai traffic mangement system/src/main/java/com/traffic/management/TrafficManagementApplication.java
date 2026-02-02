package com.traffic.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Application Entry Point
 * Backend REST API Server for Traffic Management System
 */
@SpringBootApplication
public class TrafficManagementApplication {
    
    public static void main(String[] args) {
        // Load OpenCV native library before starting Spring Boot
        loadOpenCV();
        
        SpringApplication.run(TrafficManagementApplication.class, args);
        System.out.println("\n==========================================");
        System.out.println("Traffic Management Backend API Started!");
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("Health Check: http://localhost:8080/api/traffic/health");
        System.out.println("Frontend: Open frontend/index.html in browser");
        System.out.println("==========================================\n");
    }
    
    /**
     * Load OpenCV native library with multiple fallback strategies
     */
    private static void loadOpenCV() {
        try {
            // Try to load using reflection (works even if OpenCV classes aren't available)
            Class<?> coreClass = Class.forName("org.opencv.core.Core");
            String nativeLibraryName = (String) coreClass.getField("NATIVE_LIBRARY_NAME").get(null);
            System.loadLibrary(nativeLibraryName);
            
            // Get version if available
            try {
                String version = (String) coreClass.getField("VERSION").get(null);
                System.out.println("OpenCV loaded successfully. Version: " + version);
            } catch (Exception e) {
                System.out.println("OpenCV loaded successfully.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: OpenCV classes not found. Please add OpenCV JAR to classpath.");
            System.err.println("See OPENCV_SETUP.md for installation instructions.");
            System.err.println("System will run in simulated mode.");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Warning: Could not load OpenCV native library: " + e.getMessage());
            System.err.println("Please ensure OpenCV native libraries are in your PATH.");
            System.err.println("See OPENCV_SETUP.md for installation instructions.");
            System.err.println("System will run in simulated mode.");
        } catch (Exception e) {
            System.err.println("Warning: Error loading OpenCV: " + e.getMessage());
            System.err.println("System will run in simulated mode.");
        }
    }
}
