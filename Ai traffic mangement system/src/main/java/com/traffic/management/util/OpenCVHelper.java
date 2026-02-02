package com.traffic.management.util;

import java.lang.reflect.Method;

/**
 * Helper class to access OpenCV classes via reflection
 * Allows compilation without OpenCV JAR present
 */
public class OpenCVHelper {
    
    private static boolean opencvAvailable = false;
    private static Class<?> matClass;
    private static Class<?> coreClass;
    private static Class<?> imgprocClass;
    private static Class<?> imgcodecsClass;
    private static Class<?> cascadeClassifierClass;
    private static Class<?> videoCaptureClass;
    private static Class<?> videoioClass;
    
    static {
        try {
            matClass = Class.forName("org.opencv.core.Mat");
            coreClass = Class.forName("org.opencv.core.Core");
            imgprocClass = Class.forName("org.opencv.imgproc.Imgproc");
            imgcodecsClass = Class.forName("org.opencv.imgcodecs.Imgcodecs");
            cascadeClassifierClass = Class.forName("org.opencv.objdetect.CascadeClassifier");
            videoCaptureClass = Class.forName("org.opencv.videoio.VideoCapture");
            videoioClass = Class.forName("org.opencv.videoio.Videoio");
            opencvAvailable = true;
        } catch (ClassNotFoundException e) {
            opencvAvailable = false;
        }
    }
    
    public static boolean isOpenCVAvailable() {
        return opencvAvailable;
    }
    
    public static void loadLibrary() throws Exception {
        if (opencvAvailable) {
            String nativeLibraryName = (String) coreClass.getField("NATIVE_LIBRARY_NAME").get(null);
            System.loadLibrary(nativeLibraryName);
        } else {
            throw new ClassNotFoundException("OpenCV classes not available");
        }
    }
    
    public static Object createMat() throws Exception {
        if (!opencvAvailable) return null;
        return matClass.getDeclaredConstructor().newInstance();
    }
    
    public static boolean matEmpty(Object mat) throws Exception {
        if (mat == null || !opencvAvailable) return true;
        Method emptyMethod = matClass.getMethod("empty");
        return (Boolean) emptyMethod.invoke(mat);
    }
    
    public static Class<?> getMatClass() {
        return matClass;
    }
    
    public static Class<?> getCoreClass() {
        return coreClass;
    }
    
    public static Class<?> getImgprocClass() {
        return imgprocClass;
    }
    
    public static Class<?> getImgcodecsClass() {
        return imgcodecsClass;
    }
    
    public static Class<?> getCascadeClassifierClass() {
        return cascadeClassifierClass;
    }
    
    public static Class<?> getVideoCaptureClass() {
        return videoCaptureClass;
    }
    
    public static Class<?> getVideoioClass() {
        return videoioClass;
    }
}
