# OpenCV Setup Instructions

The OpenCV Java bindings are not available via Maven Central, so they need to be set up manually.

## Option 1: Download OpenCV and Use Native Libraries (Recommended)

### Step 1: Download OpenCV
1. Visit https://opencv.org/releases/
2. Download OpenCV for Windows (e.g., `opencv-4.8.0-windows.exe`)
3. Run the installer and extract to a location (e.g., `C:\opencv`)

### Step 2: Add OpenCV JAR to Project
1. Copy `opencv-4.8.0\build\java\opencv-480.jar` to your project
2. Create `lib` folder in project root: `mkdir lib`
3. Copy the JAR: `copy "C:\opencv\build\java\opencv-480.jar" lib\`

### Step 3: Update pom.xml
Add the local JAR as a dependency:

```xml
<dependency>
    <groupId>org.opencv</groupId>
    <artifactId>opencv</artifactId>
    <version>4.8.0</version>
    <scope>system</scope>
    <systemPath>${project.basedir}/lib/opencv-480.jar</systemPath>
</dependency>
```

### Step 4: Add Native Library to PATH
**Windows:**
- Add `C:\opencv\build\java\x64` (or `x86` for 32-bit) to your system PATH
- Or copy `opencv_java480.dll` to your project root or Java bin directory

**Alternative:** Set system property in code:
```java
System.setProperty("java.library.path", "C:\\opencv\\build\\java\\x64");
```

## Option 2: Use System.load() with Full Path

Modify `TrafficManagementApplication.java`:

```java
// Instead of System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
System.load("C:\\opencv\\build\\java\\x64\\opencv_java480.dll");
```

## Option 3: Use Docker (Advanced)

Create a Docker container with OpenCV pre-installed.

## Quick Test

After setup, test with:

```java
import org.opencv.core.Core;
System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
System.out.println("OpenCV Version: " + Core.VERSION);
```

## Troubleshooting

**Error: "no opencv_java480 in java.library.path"**
- Ensure DLL is in PATH or use System.load() with full path
- Check if you're using 64-bit Java with 64-bit OpenCV (or 32-bit with 32-bit)

**Error: "UnsatisfiedLinkError"**
- Verify OpenCV version matches (480 = 4.8.0)
- Check Java architecture (x64 vs x86)
- Ensure all OpenCV dependencies are available

## For Development Without OpenCV

The system will work in simulated mode if OpenCV is not available - vehicle detection will return 0, but traffic management logic will still function with simulated counts.
