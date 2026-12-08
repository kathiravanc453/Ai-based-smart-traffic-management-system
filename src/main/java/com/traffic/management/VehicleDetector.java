package com.traffic.management;

import com.traffic.management.util.OpenCVHelper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.URL;

/**
 * Detects vehicles from live camera feed using Haar Cascade classifier
 * Uses reflection to work with or without OpenCV
 */
public class VehicleDetector {
    
    private Object vehicleClassifier; // CascadeClassifier via reflection
    private Object camera; // VideoCapture via reflection
    private boolean initialized = false;
    
    /**
     * Initializes the vehicle detector with camera and classifier
     * @param cameraIndex Camera index (usually 0 for default webcam)
     * @return true if initialization successful
     */
    public boolean initialize(int cameraIndex) {
        if (!OpenCVHelper.isOpenCVAvailable()) {
            System.out.println("OpenCV not available - VehicleDetector will return 0 counts");
            return false;
        }
        
        try {
            // Load Haar Cascade classifier using reflection
            Class<?> cascadeClass = OpenCVHelper.getCascadeClassifierClass();
            Constructor<?> cascadeConstructor = cascadeClass.getDeclaredConstructor();
            vehicleClassifier = cascadeConstructor.newInstance();
            boolean cascadeLoaded = false;
            
            // Try 1: Load from resources (JAR or classpath)
            URL cascadeUrl = getClass().getResource("/haarcascade_car.xml");
            if (cascadeUrl != null) {
                String cascadePath = cascadeUrl.getPath();
                // Fix Windows path issue (remove leading /)
                if (cascadePath.startsWith("/") && System.getProperty("os.name").toLowerCase().contains("win")) {
                    cascadePath = cascadePath.substring(1);
                }
                Method loadMethod = cascadeClass.getMethod("load", String.class);
                cascadeLoaded = (Boolean) loadMethod.invoke(vehicleClassifier, cascadePath);
            }
            
            // Try 2: Load from file system (if not in JAR)
            if (!cascadeLoaded) {
                String[] possiblePaths = {
                    "src/main/resources/haarcascade_car.xml",
                    "haarcascade_car.xml",
                    "resources/haarcascade_car.xml"
                };
                
                Method loadMethod = cascadeClass.getMethod("load", String.class);
                for (String path : possiblePaths) {
                    if ((Boolean) loadMethod.invoke(vehicleClassifier, path)) {
                        cascadeLoaded = true;
                        break;
                    }
                }
            }
            
            if (!cascadeLoaded) {
                System.err.println("Warning: Could not load Haar Cascade classifier.");
                System.err.println("Vehicle detection will use simulated counts.");
                System.err.println("To enable detection, download haarcascade_car.xml from:");
                System.err.println("https://github.com/opencv/opencv/tree/master/data/haarcascades");
                System.err.println("and place it in src/main/resources/");
                vehicleClassifier = cascadeConstructor.newInstance();
            } else {
                System.out.println("Haar Cascade classifier loaded successfully.");
            }
            
            // Initialize camera using reflection
            Class<?> videoCaptureClass = OpenCVHelper.getVideoCaptureClass();
            Constructor<?> videoCaptureConstructor = videoCaptureClass.getDeclaredConstructor(int.class);
            camera = videoCaptureConstructor.newInstance(cameraIndex);
            
            Method isOpenedMethod = videoCaptureClass.getMethod("isOpened");
            if (!(Boolean) isOpenedMethod.invoke(camera)) {
                System.err.println("Error: Could not open camera " + cameraIndex);
                return false;
            }
            
            // Set camera properties for better performance
            Class<?> videoioClass = OpenCVHelper.getVideoioClass();
            Method setMethod = videoCaptureClass.getMethod("set", int.class, double.class);
            int capPropWidth = videoioClass.getField("CAP_PROP_FRAME_WIDTH").getInt(null);
            int capPropHeight = videoioClass.getField("CAP_PROP_FRAME_HEIGHT").getInt(null);
            setMethod.invoke(camera, capPropWidth, 640.0);
            setMethod.invoke(camera, capPropHeight, 480.0);
            
            initialized = true;
            return true;
            
        } catch (Exception e) {
            System.err.println("Error initializing VehicleDetector: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Captures a frame from the camera
     * @return Mat object (as Object) containing the frame, or null if capture failed
     */
    public Object captureFrame() {
        if (!initialized || camera == null || !OpenCVHelper.isOpenCVAvailable()) {
            return null;
        }
        
        try {
            Method isOpenedMethod = OpenCVHelper.getVideoCaptureClass().getMethod("isOpened");
            if (!(Boolean) isOpenedMethod.invoke(camera)) {
                return null;
            }
            
            Object frame = OpenCVHelper.createMat();
            Method readMethod = OpenCVHelper.getVideoCaptureClass().getMethod("read", OpenCVHelper.getMatClass());
            boolean success = (Boolean) readMethod.invoke(camera, frame);
            
            if (!success || OpenCVHelper.matEmpty(frame)) {
                return null;
            }
            
            return frame;
        } catch (Exception e) {
            System.err.println("Error capturing frame: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Detects vehicles in the given frame
     * @param frame Input frame to process (as Object/Mat)
     * @return Number of vehicles detected
     */
    public int detectVehicles(Object frame) {
        if (frame == null || !OpenCVHelper.isOpenCVAvailable()) {
            return 0;
        }
        
        try {
            if (OpenCVHelper.matEmpty(frame)) {
                return 0;
            }
        } catch (Exception e) {
            return 0;
        }
        
        // If classifier is not loaded, return 0
        if (vehicleClassifier == null) {
            return 0;
        }
        
        try {
            // Check if classifier is empty
            Method emptyMethod = OpenCVHelper.getCascadeClassifierClass().getMethod("empty");
            if ((Boolean) emptyMethod.invoke(vehicleClassifier)) {
                return 0;
            }
            
            Class<?> matClass = OpenCVHelper.getMatClass();
            Class<?> imgprocClass = OpenCVHelper.getImgprocClass();
            
            // Convert to grayscale
            Object grayFrame = matClass.getDeclaredConstructor().newInstance();
            Method cvtColorMethod = imgprocClass.getMethod("cvtColor", matClass, matClass, int.class);
            int colorBgr2Gray = imgprocClass.getField("COLOR_BGR2GRAY").getInt(null);
            cvtColorMethod.invoke(null, frame, grayFrame, colorBgr2Gray);
            
            // Equalize histogram
            Method equalizeHistMethod = imgprocClass.getMethod("equalizeHist", matClass, matClass);
            equalizeHistMethod.invoke(null, grayFrame, grayFrame);
            
            // Detect vehicles
            Class<?> matOfRectClass = Class.forName("org.opencv.core.MatOfRect");
            Object vehicles = matOfRectClass.getDeclaredConstructor().newInstance();
            
            Method detectMultiScaleMethod = OpenCVHelper.getCascadeClassifierClass().getMethod(
                "detectMultiScale", matClass, matOfRectClass, double.class, int.class, int.class,
                Class.forName("org.opencv.core.Size"), Class.forName("org.opencv.core.Size"));
            
            Class<?> sizeClass = Class.forName("org.opencv.core.Size");
            Constructor<?> sizeConstructor = sizeClass.getDeclaredConstructor(double.class, double.class);
            Object minSize = sizeConstructor.newInstance(30.0, 30.0);
            Object maxSize = sizeConstructor.newInstance(300.0, 300.0);
            
            detectMultiScaleMethod.invoke(vehicleClassifier, grayFrame, vehicles, 1.1, 3, 0, minSize, maxSize);
            
            // Get array of rectangles
            Method toArrayMethod = matOfRectClass.getMethod("toArray");
            Object[] vehiclesArray = (Object[]) toArrayMethod.invoke(vehicles);
            
            // Draw bounding boxes
            Class<?> rectClass = Class.forName("org.opencv.core.Rect");
            Class<?> pointClass = Class.forName("org.opencv.core.Point");
            Class<?> scalarClass = Class.forName("org.opencv.core.Scalar");
            
            Method rectangleMethod = imgprocClass.getMethod("rectangle", matClass, pointClass, pointClass, scalarClass, int.class);
            Constructor<?> pointConstructor = pointClass.getDeclaredConstructor(double.class, double.class);
            Constructor<?> scalarConstructor = scalarClass.getDeclaredConstructor(double.class, double.class, double.class);
            
            Object greenColor = scalarConstructor.newInstance(0.0, 255.0, 0.0);
            
            for (Object vehicle : vehiclesArray) {
                int x = rectClass.getField("x").getInt(vehicle);
                int y = rectClass.getField("y").getInt(vehicle);
                int width = rectClass.getField("width").getInt(vehicle);
                int height = rectClass.getField("height").getInt(vehicle);
                
                Object pt1 = pointConstructor.newInstance((double) x, (double) y);
                Object pt2 = pointConstructor.newInstance((double) (x + width), (double) (y + height));
                
                rectangleMethod.invoke(null, frame, pt1, pt2, greenColor, 2);
            }
            
            // Release resources
            Method releaseMethod = matClass.getMethod("release");
            releaseMethod.invoke(grayFrame);
            releaseMethod.invoke(vehicles);
            
            return vehiclesArray.length;
            
        } catch (Exception e) {
            System.err.println("Error detecting vehicles: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Releases camera resources
     */
    public void release() {
        if (camera != null && OpenCVHelper.isOpenCVAvailable()) {
            try {
                Method releaseMethod = OpenCVHelper.getVideoCaptureClass().getMethod("release");
                releaseMethod.invoke(camera);
            } catch (Exception e) {
                // Ignore
            }
        }
        initialized = false;
    }
    
    /**
     * Checks if detector is initialized
     * @return true if initialized
     */
    public boolean isInitialized() {
        return initialized;
    }
}
