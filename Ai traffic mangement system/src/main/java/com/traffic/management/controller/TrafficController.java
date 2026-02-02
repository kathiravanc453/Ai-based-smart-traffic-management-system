package com.traffic.management.controller;

import com.traffic.management.model.RoadInfo;
import com.traffic.management.model.TrafficStatus;
import com.traffic.management.service.TrafficManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Traffic Management API
 */
@RestController
@RequestMapping("/api/traffic")
@CrossOrigin(origins = "*") // Allow frontend to access from any origin
public class TrafficController {
    
    @Autowired
    private TrafficManagementService trafficService;
    
    /**
     * Get current traffic status
     * GET /api/traffic/status
     */
    @GetMapping("/status")
    public ResponseEntity<TrafficStatus> getStatus() {
        TrafficStatus status = trafficService.processAndGetStatus();
        return ResponseEntity.ok(status);
    }
    
    /**
     * Get information for all roads
     * GET /api/traffic/roads
     */
    @GetMapping("/roads")
    public ResponseEntity<List<RoadInfo>> getAllRoads() {
        List<RoadInfo> roads = trafficService.getAllRoadsInfo();
        return ResponseEntity.ok(roads);
    }
    
    /**
     * Get current vehicle count from camera
     * GET /api/traffic/vehicle-count
     */
    @GetMapping("/vehicle-count")
    public ResponseEntity<Map<String, Object>> getVehicleCount() {
        Map<String, Object> response = new HashMap<>();
        response.put("count", trafficService.getCurrentVehicleCount());
        response.put("initialized", trafficService.isInitialized());
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint
     * GET /api/traffic/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Traffic Management System");
        response.put("initialized", String.valueOf(trafficService.isInitialized()));
        return ResponseEntity.ok(response);
    }
}
