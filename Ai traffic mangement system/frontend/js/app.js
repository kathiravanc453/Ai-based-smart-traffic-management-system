
/**
 * Main Application Logic
 */
const api = new TrafficAPI();
let updateInterval = null;
let videoInterval = null;

// Initialize application
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
});

async function initializeApp() {
    console.log('Initializing Traffic Management Frontend...');
    
    // Check backend connection
    await checkConnection();
    
    // Start periodic updates
    startUpdates();
    
    // Start video stream
    startVideoStream();
}

/**
 * Check backend connection
 */
async function checkConnection() {
    try {
        const health = await api.healthCheck();
        updateConnectionStatus(true);
        updateSystemStatus(health.statusMessage || 'Connected');
        console.log('Backend connected:', health);
    } catch (error) {
        updateConnectionStatus(false);
        updateSystemStatus('Disconnected - Check if backend is running');
        console.error('Backend connection failed:', error);
    }
}

/**
 * Start periodic status updates
 */
function startUpdates() {
    // Update every 1 second
    updateInterval = setInterval(async () => {
        try {
            await updateStatus();
            await updateRoads();
        } catch (error) {
            console.error('Error updating status:', error);
            updateConnectionStatus(false);
        }
    }, 1000);
}

/**
 * Start video stream updates
 */
function startVideoStream() {
    // Update video frame every 100ms (10 FPS)
    videoInterval = setInterval(async () => {
        try {
            await updateVideoFrame();
        } catch (error) {
            console.error('Error updating video:', error);
            // Don't show error for every failed frame
        }
    }, 100);
}

/**
 * Update traffic status
 */
async function updateStatus() {
    try {
        const status = await api.getStatus();
        
        // Update active road
        document.getElementById('activeRoad').textContent = `Road ${status.currentGreenRoad + 1}`;
        
        // Update green time
        document.getElementById('greenTime').textContent = status.remainingTime;
        
        // Update emergency status
        const emergencyEl = document.getElementById('emergencyStatus');
        if (status.emergencyActive) {
            emergencyEl.textContent = 'ACTIVE';
            emergencyEl.className = 'emergency-text';
        } else {
            emergencyEl.textContent = 'None';
            emergencyEl.className = 'normal';
        }
        
        // Update system status
        if (status.statusMessage) {
            updateSystemStatus(status.statusMessage);
        }
        
    } catch (error) {
        console.error('Error updating status:', error);
    }
}

/**
 * Update roads information
 */
async function updateRoads() {
    try {
        const roads = await api.getRoads();
        const container = document.getElementById('roadsContainer');
        
        container.innerHTML = '';
        
        roads.forEach(road => {
            const roadCard = createRoadCard(road);
            container.appendChild(roadCard);
        });
        
    } catch (error) {
        console.error('Error updating roads:', error);
    }
}

/**
 * Create road card element
 */
function createRoadCard(road) {
    const card = document.createElement('div');
    card.className = 'road-card';
    
    if (road.isGreen) {
        card.classList.add('active');
    }
    
    if (road.density === 'EMERGENCY') {
        card.classList.add('emergency');
    }
    
    const densityClass = `density-${road.density.toLowerCase()}`;
    
    card.innerHTML = `
        <div class="road-header">
            <span class="road-number">Road ${road.roadNumber}</span>
            <span class="density-badge ${densityClass}">${road.density}</span>
        </div>
        <div class="road-stats">
            <div class="stat-item">
                <span class="stat-label">Vehicles:</span>
                <span class="stat-value">${road.vehicleCount}</span>
            </div>
            <div class="stat-item">
                <span class="stat-label">Status:</span>
                <span class="stat-value">
                    ${road.isGreen ? '<span class="green-indicator"></span>GREEN' : 'RED'}
                </span>
            </div>
            ${road.isGreen ? `
            <div class="stat-item">
                <span class="stat-label">Time Remaining:</span>
                <span class="stat-value">${road.greenTimeRemaining}s</span>
            </div>
            ` : ''}
        </div>
    `;
    
    return card;
}

/**
 * Update video frame
 */
async function updateVideoFrame() {
    try {
        const frameData = await api.getVideoFrame();
        
        if (frameData.image) {
            document.getElementById('videoFrame').src = frameData.image;
        }
        
        // Update vehicle count from status
        const status = await api.getStatus();
        if (status.roadVehicleCounts && status.roadVehicleCounts.length > 0) {
            const totalVehicles = status.roadVehicleCounts.reduce((a, b) => a + b, 0);
            document.getElementById('vehicleCount').textContent = totalVehicles;
        }
        
    } catch (error) {
        // Silently handle video errors (network issues, etc.)
        // Don't spam console with errors
    }
}

/**
 * Update connection status indicator
 */
function updateConnectionStatus(connected) {
    const statusEl = document.getElementById('connectionStatus');
    if (connected) {
        statusEl.textContent = 'Connected';
        statusEl.className = 'status-badge connected';
    } else {
        statusEl.textContent = 'Disconnected';
        statusEl.className = 'status-badge disconnected';
    }
}

/**
 * Update system status message
 */
function updateSystemStatus(message) {
    const statusEl = document.getElementById('systemStatus');
    statusEl.textContent = message;
}

// Cleanup on page unload
window.addEventListener('beforeunload', () => {
    if (updateInterval) {
        clearInterval(updateInterval);
    }
    if (videoInterval) {
        clearInterval(videoInterval);
    }
});
