package com.traffic.management;

import com.traffic.management.util.OpenCVHelper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Manages display overlays on video frames
 * Uses reflection to work with or without OpenCV
 */
public class DisplayManager {
    
    private static final double FONT_SCALE = 0.7;
    private static final int THICKNESS = 2;
    
    /**
     * Draws traffic information overlay on the frame
     * @param frame Frame to draw on (as Object/Mat)
     * @param roadCounts Vehicle counts for each road (4 roads)
     * @param densities Traffic density levels for each road
     * @param currentGreenRoad Currently active green road (0-3)
     * @param remainingTime Remaining green signal time in seconds
     * @param emergencyActive Whether emergency priority is active
     */
    public void drawOverlay(Object frame, int[] roadCounts, TrafficDensity[] densities, 
                           int currentGreenRoad, int remainingTime, boolean emergencyActive) {
        if (frame == null || !OpenCVHelper.isOpenCVAvailable()) {
            return;
        }
        
        try {
            if (OpenCVHelper.matEmpty(frame)) {
                return;
            }
        } catch (Exception e) {
            return;
        }
        
        try {
            Class<?> matClass = OpenCVHelper.getMatClass();
            Class<?> imgprocClass = OpenCVHelper.getImgprocClass();
            Class<?> pointClass = Class.forName("org.opencv.core.Point");
            Class<?> scalarClass = Class.forName("org.opencv.core.Scalar");
            
            Constructor<?> pointConstructor = pointClass.getDeclaredConstructor(double.class, double.class);
            Constructor<?> scalarConstructor = scalarClass.getDeclaredConstructor(double.class, double.class, double.class);
            
            Object textColor = scalarConstructor.newInstance(0.0, 255.0, 255.0); // Yellow
            Object emergencyColor = scalarConstructor.newInstance(0.0, 0.0, 255.0); // Red
            Object greenColor = scalarConstructor.newInstance(0.0, 255.0, 0.0); // Green
            
            int font = imgprocClass.getField("FONT_HERSHEY_SIMPLEX").getInt(null);
            Method putTextMethod = imgprocClass.getMethod("putText", matClass, String.class, pointClass, int.class, double.class, scalarClass, int.class);
            
            int yOffset = 30;
            int lineHeight = 30;
            
            // Title
            Object titlePoint = pointConstructor.newInstance(10.0, (double) yOffset);
            putTextMethod.invoke(null, frame, "AI Traffic Management System", titlePoint, font, 0.8, textColor, THICKNESS);
            yOffset += lineHeight + 10;
            
            // Road information
            for (int i = 0; i < 4; i++) {
                String roadLabel = "Road " + (i + 1) + ":";
                String countText = roadCounts[i] + " vehicles";
                String densityText = "[" + densities[i].toString() + "]";
                
                Object roadColor = (i == currentGreenRoad) ? greenColor : textColor;
                
                String roadInfo = roadLabel + " " + countText + " " + densityText;
                if (i == currentGreenRoad) {
                    roadInfo += " [GREEN]";
                }
                
                Object roadPoint = pointConstructor.newInstance(10.0, (double) yOffset);
                putTextMethod.invoke(null, frame, roadInfo, roadPoint, font, FONT_SCALE, roadColor, THICKNESS);
                yOffset += lineHeight;
            }
            
            yOffset += 10;
            
            // Current green road status
            String greenStatus = "Active: Road " + (currentGreenRoad + 1) + 
                               " | Time Remaining: " + remainingTime + "s";
            Object statusPoint = pointConstructor.newInstance(10.0, (double) yOffset);
            putTextMethod.invoke(null, frame, greenStatus, statusPoint, font, FONT_SCALE, greenColor, THICKNESS);
            yOffset += lineHeight;
            
            // Emergency status
            if (emergencyActive) {
                Object emergencyPoint = pointConstructor.newInstance(10.0, (double) yOffset);
                putTextMethod.invoke(null, frame, "EMERGENCY PRIORITY ACTIVE", emergencyPoint, font, 0.9, emergencyColor, THICKNESS + 1);
            }
            
        } catch (Exception e) {
            System.err.println("Error drawing overlay: " + e.getMessage());
        }
    }
    
    /**
     * Draws a simple text overlay (for testing)
     * @param frame Frame to draw on
     * @param text Text to display
     * @param position Position to draw text (x, y)
     */
    public void drawText(Object frame, String text, double x, double y) {
        if (frame == null || !OpenCVHelper.isOpenCVAvailable() || text == null) {
            return;
        }
        
        try {
            Class<?> matClass = OpenCVHelper.getMatClass();
            Class<?> imgprocClass = OpenCVHelper.getImgprocClass();
            Class<?> pointClass = Class.forName("org.opencv.core.Point");
            Class<?> scalarClass = Class.forName("org.opencv.core.Scalar");
            
            Constructor<?> pointConstructor = pointClass.getDeclaredConstructor(double.class, double.class);
            Constructor<?> scalarConstructor = scalarClass.getDeclaredConstructor(double.class, double.class, double.class);
            
            Object textColor = scalarConstructor.newInstance(0.0, 255.0, 255.0);
            int font = imgprocClass.getField("FONT_HERSHEY_SIMPLEX").getInt(null);
            Method putTextMethod = imgprocClass.getMethod("putText", matClass, String.class, pointClass, int.class, double.class, scalarClass, int.class);
            
            Object point = pointConstructor.newInstance(x, y);
            putTextMethod.invoke(null, frame, text, point, font, FONT_SCALE, textColor, THICKNESS);
        } catch (Exception e) {
            // Ignore errors
        }
    }
}
