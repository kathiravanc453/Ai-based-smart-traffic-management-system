# Quick Start Guide

## Problem: OpenCV Dependency

OpenCV Java bindings are **not available in Maven Central**, so they must be installed manually.

## Solution: Two Options

### Option 1: Install OpenCV (Recommended for Full Functionality)

1. **Download OpenCV**
   - Visit: https://opencv.org/releases/
   - Download: `opencv-4.8.0-windows.exe` (or latest version)
   - Run installer and extract (e.g., to `C:\opencv`)

2. **Run Setup Script**
   ```powershell
   .\setup-opencv.ps1
   ```
   Follow the prompts to configure OpenCV.

3. **Or Manual Setup**:
   - Create `lib` folder: `mkdir lib`
   - Copy `opencv-4.8.0\build\java\opencv-480.jar` to `lib\opencv-480.jar`
   - Uncomment OpenCV dependency in `pom.xml` (see pom.xml comments)
   - Add `opencv-4.8.0\build\java\x64` to your PATH

4. **Build and Run**:
   ```powershell
   mvn clean compile
   mvn spring-boot:run
   ```

### Option 2: Run Without OpenCV (Simulated Mode)

The system can run **without OpenCV** in simulated mode:

1. **Comment out OpenCV imports** (temporary workaround):
   - The code will use simulated vehicle counts
   - All traffic management logic still works
   - Camera features will be disabled

2. **Quick Fix for Compilation**:
   - Download a minimal OpenCV JAR or use reflection-based loading
   - See `OPENCV_SETUP.md` for details

## Current Status

**The project currently requires OpenCV JAR to compile** because code directly imports OpenCV classes.

### Immediate Fix Options:

**A. Add OpenCV JAR manually:**
1. Download OpenCV from https://opencv.org/releases/
2. Extract and copy `build/java/opencv-480.jar` to `lib/` folder
3. Uncomment the OpenCV dependency in `pom.xml`
4. Run `mvn clean compile`

**B. Use provided setup script:**
```powershell
.\setup-opencv.ps1
```

**C. Temporary workaround - Modify code to use reflection:**
- This requires refactoring all OpenCV imports to use reflection
- More complex but allows compilation without OpenCV

## Recommended Next Steps

1. **Install OpenCV** (Option 1) for full functionality
2. **Run setup script** to automate configuration
3. **Build and test** the application

## Testing Without Camera

Even with OpenCV installed, if camera is not available:
- System will run in simulated mode
- Traffic management logic still functions
- Frontend will display simulated data

## Need Help?

See `OPENCV_SETUP.md` for detailed OpenCV installation instructions.
