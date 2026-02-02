# Build Fix: OpenCV Dependency Issue

## Current Error

```
[ERROR] cannot find symbol: class Core
[ERROR] cannot find symbol: class Mat
[ERROR] cannot find symbol: variable Imgcodecs
```

**Root Cause**: OpenCV Java classes are imported but the OpenCV JAR is not in the classpath.

## Quick Fix (Choose One)

### Fix 1: Install OpenCV and Uncomment Dependency (Recommended)

1. **Download OpenCV**:
   ```
   https://opencv.org/releases/
   Download: opencv-4.8.0-windows.exe
   ```

2. **Extract OpenCV** (e.g., to `C:\opencv`)

3. **Copy JAR to project**:
   ```powershell
   mkdir lib
   copy "C:\opencv\build\java\opencv-480.jar" lib\
   ```

4. **Uncomment OpenCV dependency in pom.xml**:
   Find this section (around line 47-55) and uncomment:
   ```xml
   <dependency>
       <groupId>org.opencv</groupId>
       <artifactId>opencv</artifactId>
       <version>4.8.0</version>
       <scope>system</scope>
       <systemPath>${project.basedir}/lib/opencv-480.jar</systemPath>
   </dependency>
   ```

5. **Build**:
   ```powershell
   mvn clean compile
   ```

### Fix 2: Use Setup Script

```powershell
.\setup-opencv.ps1
```

The script will guide you through the setup process.

### Fix 3: Temporary - Comment Out OpenCV Code

If you just want to test the Spring Boot backend without OpenCV:

1. Temporarily comment out OpenCV-dependent code
2. System will run in simulated mode
3. **Note**: This requires code changes and is not recommended for production

## After Fix

Once OpenCV is configured:

```powershell
# Build
mvn clean compile

# Run backend
mvn spring-boot:run

# Backend will start on http://localhost:8080
# Open frontend/index.html in browser
```

## Verify Installation

After setup, test with:

```powershell
mvn clean compile
```

Should complete without errors.

## Still Having Issues?

1. Check `OPENCV_SETUP.md` for detailed instructions
2. Verify OpenCV JAR path in `pom.xml`
3. Ensure OpenCV native DLL is in PATH (or use System.load() with full path)
4. Check Java version: `java -version` (should be 11+)
