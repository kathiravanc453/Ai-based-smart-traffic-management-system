# PowerShell script to set up OpenCV for the Traffic Management System

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "OpenCV Setup for Traffic Management" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if OpenCV is already installed
$opencvPath = $env:OPENCV_DIR
if (-not $opencvPath) {
    Write-Host "OpenCV installation directory not found in OPENCV_DIR environment variable." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Please choose an option:" -ForegroundColor Yellow
    Write-Host "1. I have OpenCV installed (I'll provide the path)" -ForegroundColor Green
    Write-Host "2. Download and install OpenCV automatically" -ForegroundColor Green
    Write-Host "3. Skip OpenCV setup (system will use simulated mode)" -ForegroundColor Yellow
    Write-Host ""
    $choice = Read-Host "Enter your choice (1/2/3)"
    
    if ($choice -eq "1") {
        $opencvPath = Read-Host "Enter OpenCV installation path (e.g., C:\opencv)"
    } elseif ($choice -eq "2") {
        Write-Host "Please download OpenCV from: https://opencv.org/releases/" -ForegroundColor Yellow
        Write-Host "Extract it and run this script again with option 1." -ForegroundColor Yellow
        exit
    } else {
        Write-Host "Skipping OpenCV setup. System will work in simulated mode." -ForegroundColor Yellow
        exit
    }
}

# Verify OpenCV installation
if (-not (Test-Path "$opencvPath\build\java\opencv-480.jar")) {
    Write-Host "Error: OpenCV JAR not found at $opencvPath\build\java\opencv-480.jar" -ForegroundColor Red
    Write-Host "Please verify your OpenCV installation path." -ForegroundColor Red
    exit 1
}

Write-Host "OpenCV found at: $opencvPath" -ForegroundColor Green

# Create lib directory if it doesn't exist
if (-not (Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib" | Out-Null
    Write-Host "Created lib directory" -ForegroundColor Green
}

# Copy OpenCV JAR
$jarSource = "$opencvPath\build\java\opencv-480.jar"
$jarDest = "lib\opencv-480.jar"

if (Test-Path $jarSource) {
    Copy-Item -Path $jarSource -Destination $jarDest -Force
    Write-Host "Copied OpenCV JAR to lib\opencv-480.jar" -ForegroundColor Green
} else {
    Write-Host "Warning: OpenCV JAR not found. Please check your OpenCV installation." -ForegroundColor Yellow
}

# Update pom.xml to include OpenCV dependency
Write-Host ""
Write-Host "Updating pom.xml..." -ForegroundColor Cyan

$pomContent = Get-Content "pom.xml" -Raw

# Check if OpenCV dependency is already uncommented
if ($pomContent -match '<dependency>\s*<groupId>org\.opencv</groupId>') {
    Write-Host "OpenCV dependency already configured in pom.xml" -ForegroundColor Green
} else {
    # Uncomment the OpenCV dependency
    $pomContent = $pomContent -replace '<!--\s*<dependency>\s*<groupId>org\.opencv</groupId>.*?</dependency>\s*-->', '<dependency>
            <groupId>org.opencv</groupId>
            <artifactId>opencv</artifactId>
            <version>4.8.0</version>
            <scope>system</scope>
            <systemPath>${project.basedir}/lib/opencv-480.jar</systemPath>
        </dependency>'
    
    Set-Content -Path "pom.xml" -Value $pomContent -NoNewline
    Write-Host "Updated pom.xml with OpenCV dependency" -ForegroundColor Green
}

# Add OpenCV native library to PATH (for current session)
$nativePath = "$opencvPath\build\java\x64"
if (Test-Path $nativePath) {
    $env:PATH = "$nativePath;$env:PATH"
    Write-Host "Added OpenCV native library to PATH (current session)" -ForegroundColor Green
    Write-Host "To make this permanent, add $nativePath to your system PATH environment variable" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Setup Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "1. Run: mvn clean compile" -ForegroundColor White
Write-Host "2. Run: mvn spring-boot:run" -ForegroundColor White
Write-Host ""
Write-Host "Note: If you get 'UnsatisfiedLinkError', ensure OpenCV DLL is in your PATH" -ForegroundColor Yellow
Write-Host "      or modify TrafficManagementApplication.java to use System.load() with full path" -ForegroundColor Yellow
