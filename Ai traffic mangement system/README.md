# AI Traffic Management System

A Java-based AI Traffic Management System with **separated Frontend and Backend** architecture. The backend uses OpenCV for live vehicle detection and provides a REST API, while the frontend is a modern web application that consumes the API.

## ⚠️ Important: OpenCV Setup Required

**OpenCV Java bindings are NOT available in Maven Central** and must be installed manually before building.

**Quick Fix**: See `BUILD_FIX.md` for immediate solution, or run `.\setup-opencv.ps1`

**Detailed Instructions**: See `OPENCV_SETUP.md` for complete setup guide.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (Web UI)                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │  HTML/CSS    │  │  JavaScript  │  │   API Calls  │     │
│  │   (UI)       │  │   (Logic)    │  │   (Fetch)    │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
                          │ HTTP/REST
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                 BACKEND (Spring Boot API)                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │  REST API    │  │   Service    │  │   OpenCV     │     │
│  │ Controllers  │  │    Layer     │  │  Detection   │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Separated Architecture**: Frontend and Backend are completely independent
- **REST API Backend**: Spring Boot REST API with OpenCV vehicle detection
- **Modern Web Frontend**: HTML/CSS/JavaScript frontend with real-time updates
- **Live Vehicle Detection**: Real-time vehicle detection from webcam using Haar Cascade
- **Traffic Density Analysis**: Automatic classification (Low, Medium, High, Emergency)
- **Dynamic Signal Timing**: Green signal duration adjusts based on traffic density
- **4-Road Junction Control**: Intelligent priority system
- **Emergency Priority**: Extended green time for emergency situations
- **Real-time Updates**: Frontend polls backend API for live data

## Project Structure

```
Ai traffic mangement system/
├── frontend/                          # Frontend Web Application
│   ├── index.html                    # Main HTML page
│   ├── css/
│   │   └── styles.css                # Styling
│   └── js/
│       ├── api.js                    # API client
│       └── app.js                    # Application logic
│
├── src/main/java/com/traffic/management/
│   ├── TrafficManagementApplication.java  # Spring Boot entry point
│   ├── controller/                   # REST API Controllers
│   │   ├── TrafficController.java    # Traffic status endpoints
│   │   └── VideoStreamController.java # Video streaming endpoint
│   ├── service/                      # Business Logic Layer
│   │   └── TrafficManagementService.java
│   ├── model/                        # Data Transfer Objects
│   │   ├── TrafficStatus.java
│   │   └── RoadInfo.java
│   ├── VehicleDetector.java         # OpenCV vehicle detection
│   ├── TrafficDensityAnalyzer.java   # Density classification
│   ├── SignalTimingCalculator.java  # Signal timing logic
│   ├── JunctionController.java      # 4-road junction control
│   ├── EmergencyPriorityHandler.java # Emergency logic
│   └── DisplayManager.java          # (Legacy - for reference)
│
├── src/main/resources/
│   ├── application.properties        # Spring Boot config
│   └── haarcascade_car.xml          # (Download separately)
│
├── pom.xml                           # Maven dependencies
└── README.md                         # This file
```

## Prerequisites

### Backend Requirements

1. **Java Development Kit (JDK) 11 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/

2. **Apache Maven 3.6+**
   - Download from: https://maven.apache.org/download.cgi
   - Add to PATH environment variable

3. **OpenCV Installation (REQUIRED)**
   - ⚠️ **OpenCV is NOT available in Maven Central** - must be installed manually
   - **Quick Setup**: Run `.\setup-opencv.ps1` script
   - **Manual Setup**: See `BUILD_FIX.md` or `OPENCV_SETUP.md`
   - Download from: https://opencv.org/releases/
   - Extract and add JAR to `lib/` folder, then uncomment dependency in `pom.xml`

4. **Webcam/Camera**
   - Default camera (index 0) will be used
   - Ensure camera permissions are granted

### Frontend Requirements

- **Modern Web Browser** (Chrome, Firefox, Edge, Safari)
- **No additional installation needed** - Pure HTML/CSS/JavaScript

## Installation & Setup

### Step 1: Clone/Download Project

```bash
cd "Ai traffic mangement system"
```

### Step 2: Install OpenCV (Required)

**Option A: Use Setup Script (Recommended)**
```powershell
.\setup-opencv.ps1
```

**Option B: Manual Installation**
1. Download OpenCV from https://opencv.org/releases/
2. Extract (e.g., to `C:\opencv`)
3. Copy `opencv-4.8.0\build\java\opencv-480.jar` to `lib\opencv-480.jar`
4. Uncomment OpenCV dependency in `pom.xml` (see comments in pom.xml)
5. Add `opencv-4.8.0\build\java\x64` to your PATH

**See `BUILD_FIX.md` for detailed instructions.**

### Step 3: Download Haar Cascade Classifier (Optional)

```bash
# Download haarcascade_car.xml from:
# https://github.com/opencv/opencv/tree/master/data/haarcascades
# Place in: src/main/resources/haarcascade_car.xml
```

### Step 4: Build Backend

```bash
mvn clean compile
```

Or build JAR:

```bash
mvn clean package
```

## Running the Application

### Option 1: Run Backend with Maven

```bash
# Start backend server
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Option 2: Run Backend JAR

```bash
# Build JAR first
mvn clean package

# Run JAR
java -jar target/ai-traffic-management-system-1.0.0.jar
```

### Step 4: Open Frontend

Once the backend is running:

1. **Open `frontend/index.html` in your web browser**
   - Simply double-click the file, or
   - Right-click → Open with → Browser

2. **Or use a local web server** (recommended for CORS):
   ```bash
   # Using Python 3
   cd frontend
   python -m http.server 3000
   # Then open: http://localhost:3000
   
   # Using Node.js (if you have http-server installed)
   npx http-server frontend -p 3000
   ```

The frontend will automatically connect to the backend API at `http://localhost:8080`

## API Endpoints

### Backend REST API (Base URL: `http://localhost:8080/api`)

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/traffic/status` | GET | Get current traffic status (all roads, active road, timing) |
| `/traffic/roads` | GET | Get detailed information for all 4 roads |
| `/traffic/vehicle-count` | GET | Get current vehicle count from camera |
| `/traffic/health` | GET | Health check endpoint |
| `/video/frame` | GET | Get current video frame as base64 encoded image |

### Example API Response

**GET `/api/traffic/status`**
```json
{
  "roadVehicleCounts": [5, 12, 8, 20],
  "densities": ["LOW", "MEDIUM", "MEDIUM", "HIGH"],
  "currentGreenRoad": 3,
  "remainingTime": 25,
  "emergencyActive": false,
  "statusMessage": "System Running"
}
```

**GET `/api/traffic/roads`**
```json
[
  {
    "roadNumber": 1,
    "vehicleCount": 5,
    "density": "LOW",
    "green": false,
    "greenTimeRemaining": 0
  },
  {
    "roadNumber": 4,
    "vehicleCount": 20,
    "density": "HIGH",
    "green": true,
    "greenTimeRemaining": 25
  }
]
```

## How It Works

### Backend Flow

1. **Spring Boot Application** starts and loads OpenCV native library
2. **TrafficManagementService** initializes camera and detection components
3. **REST Controllers** expose API endpoints for frontend
4. **Service Layer** processes frames, detects vehicles, analyzes traffic
5. **Junction Controller** manages 4-road priority and signal timing
6. **API returns** JSON data to frontend

### Frontend Flow

1. **HTML Page** loads and initializes JavaScript
2. **API Client** (`api.js`) makes HTTP requests to backend
3. **Application Logic** (`app.js`) updates UI with received data
4. **Video Stream** updates every 100ms (10 FPS)
5. **Status Updates** refresh every 1 second
6. **UI Components** display:
   - Live camera feed
   - Vehicle counts per road
   - Traffic density levels
   - Active green road
   - Remaining green time
   - Emergency status

### Traffic Management Logic

1. **Vehicle Detection**: Camera captures frames → Haar Cascade detects vehicles
2. **4-Road Simulation**: Single camera feed rotated across 4 roads with variations
3. **Density Analysis**: Vehicle counts classified as Low/Medium/High/Emergency
4. **Signal Timing**: 
   - Low (0-5): 10 seconds
   - Medium (6-15): 20 seconds
   - High (16-25): 30 seconds
   - Emergency (26+): 30s + 20s extension
5. **Priority Control**: Road with highest traffic gets green signal
6. **Emergency Handling**: Extended green time when traffic exceeds threshold

## Development

### Backend Development

- **Main Class**: `TrafficManagementApplication.java`
- **API Controllers**: `controller/` package
- **Business Logic**: `service/` package
- **Data Models**: `model/` package

### Frontend Development

- **Main Page**: `frontend/index.html`
- **Styling**: `frontend/css/styles.css`
- **API Client**: `frontend/js/api.js`
- **App Logic**: `frontend/js/app.js`

### Modifying API Base URL

Edit `frontend/js/api.js`:
```javascript
constructor(baseUrl = 'http://localhost:8080/api') {
    this.baseUrl = baseUrl;
}
```

Or edit `frontend/js/app.js`:
```javascript
const api = new TrafficAPI('http://your-backend-url:8080/api');
```

### Changing Backend Port

Edit `src/main/resources/application.properties`:
```properties
server.port=8080  # Change to desired port
```

## Troubleshooting

### Backend Issues

**Camera Not Opening**
- Check camera permissions
- Try different camera index in `TrafficManagementService.java`
- Ensure no other app is using the camera

**OpenCV Native Library Error**
- **Windows**: Add OpenCV DLLs to PATH or copy to project root
- **Linux**: Install OpenCV: `sudo apt-get install libopencv-java`
- **macOS**: `brew install opencv`

**Port Already in Use**
- Change port in `application.properties`
- Or stop other application using port 8080

### Frontend Issues

**Cannot Connect to Backend**
- Ensure backend is running on `http://localhost:8080`
- Check browser console for CORS errors
- Use a local web server instead of opening HTML directly

**Video Not Displaying**
- Check backend `/api/video/frame` endpoint
- Verify camera is working in backend
- Check browser console for errors

**CORS Errors**
- Backend has `@CrossOrigin(origins = "*")` - should work
- If issues persist, use a local web server for frontend

### Performance

**Slow Video Updates**
- Reduce video update frequency in `frontend/js/app.js`
- Change `setInterval` from 100ms to 200ms or higher

**High CPU Usage**
- Backend processes frames every 2 seconds (configurable)
- Frontend polls every 1 second (configurable)

## Customization

### Adjust Traffic Thresholds

Edit `TrafficDensityAnalyzer.java`:
```java
private static final int LOW_THRESHOLD = 5;
private static final int MEDIUM_THRESHOLD = 15;
private static final int HIGH_THRESHOLD = 25;
```

### Change Signal Timing

Edit `SignalTimingCalculator.java`:
```java
private static final int LOW_TRAFFIC_TIME = 10;
private static final int MEDIUM_TRAFFIC_TIME = 20;
private static final int HIGH_TRAFFIC_TIME = 30;
```

### Modify Update Intervals

**Backend** (`TrafficManagementService.java`):
```java
if (currentTime - lastUpdateTime > 2000) { // Change 2000ms
```

**Frontend** (`frontend/js/app.js`):
```javascript
setInterval(async () => { ... }, 1000); // Change 1000ms
setInterval(async () => { ... }, 100);  // Change 100ms for video
```

## Deployment

### Backend Deployment

1. Build JAR: `mvn clean package`
2. Deploy JAR to server
3. Run: `java -jar ai-traffic-management-system-1.0.0.jar`
4. Configure port and other settings in `application.properties`

### Frontend Deployment

1. Copy `frontend/` directory to web server
2. Update API base URL in `frontend/js/api.js` to point to backend
3. Serve via Apache, Nginx, or any web server
4. Or deploy to static hosting (GitHub Pages, Netlify, etc.)

## Future Enhancements

- WebSocket support for real-time updates (instead of polling)
- Multiple camera support (one per road)
- Machine learning-based detection (YOLO, SSD)
- Database logging of traffic patterns
- User authentication and authorization
- Mobile-responsive design improvements
- Real-time notifications
- Historical data visualization

## License

This project is provided as-is for educational and demonstration purposes.

## Acknowledgments

- OpenCV for computer vision capabilities
- Spring Boot for REST API framework
- Haar Cascade classifiers for vehicle detection

---

**Note**: This system is designed for demonstration and educational purposes. For production traffic management systems, additional safety measures, hardware integration, and regulatory compliance would be required.
