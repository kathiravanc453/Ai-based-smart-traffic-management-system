package com.traffic.management.controller;

import com.traffic.management.VehicleDetector;
import com.traffic.management.util.OpenCVHelper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for video streaming
 */
@RestController
@RequestMapping("/api/video")
@CrossOrigin(origins = "*")
public class VideoStreamController {
    
    private VehicleDetector vehicleDetector;
    private static final int CAMERA_INDEX = 0;
    
    @PostConstruct
    public void initialize() {
        try {
            if (OpenCVHelper.isOpenCVAvailable()) {
                OpenCVHelper.loadLibrary();
                vehicleDetector = new VehicleDetector();
                vehicleDetector.initialize(CAMERA_INDEX);
            } else {
                System.err.println("OpenCV not available - video streaming disabled");
            }
        } catch (Exception e) {
            System.err.println("Error initializing video stream: " + e.getMessage());
        }
    }
    
    /**
     * Get current frame as base64 encoded image
     * GET /api/video/frame
     */
    @GetMapping(value = "/frame", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, String>> getFrame() {
        Map<String, String> response = new HashMap<>();
        
        try {
            if (vehicleDetector == null || !vehicleDetector.isInitialized()) {
                response.put("error", "Camera not initialized");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }
            
            if (!OpenCVHelper.isOpenCVAvailable()) {
                response.put("error", "OpenCV not available");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }
            
            Object frame = vehicleDetector.captureFrame();
            if (frame == null || isMatEmpty(frame)) {
                response.put("error", "Failed to capture frame");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
            
            // Detect vehicles (draws bounding boxes)
            vehicleDetector.detectVehicles(frame);
            
            // Convert Mat to byte array using reflection
            byte[] imageBytes = encodeMatToJpeg(frame);
            if (imageBytes == null) {
                response.put("error", "Failed to encode frame");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
            
            // Encode to base64
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            response.put("image", "data:image/jpeg;base64," + base64Image);
            response.put("timestamp", String.valueOf(System.currentTimeMillis()));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    private boolean isMatEmpty(Object mat) {
        if (mat == null || !OpenCVHelper.isOpenCVAvailable()) return true;
        try {
            Method emptyMethod = OpenCVHelper.getMatClass().getMethod("empty");
            return (Boolean) emptyMethod.invoke(mat);
        } catch (Exception e) {
            return true;
        }
    }
    
    private byte[] encodeMatToJpeg(Object mat) {
        if (!OpenCVHelper.isOpenCVAvailable() || mat == null) return null;
        try {
            // Create MatOfByte
            Class<?> matOfByteClass = Class.forName("org.opencv.core.MatOfByte");
            Constructor<?> matOfByteConstructor = matOfByteClass.getDeclaredConstructor();
            Object matOfByte = matOfByteConstructor.newInstance();
            
            // Call Imgcodecs.imencode
            Class<?> imgcodecsClass = OpenCVHelper.getImgcodecsClass();
            Method imencodeMethod = imgcodecsClass.getMethod("imencode", String.class, 
                OpenCVHelper.getMatClass(), matOfByteClass);
            boolean success = (Boolean) imencodeMethod.invoke(null, ".jpg", mat, matOfByte);
            
            if (success) {
                // Get byte array from MatOfByte
                Method toArrayMethod = matOfByteClass.getMethod("toArray");
                return (byte[]) toArrayMethod.invoke(matOfByte);
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error encoding Mat to JPEG: " + e.getMessage());
            return null;
        }
    }
}
