/**
 * Main Application Logic
 */
const api = new TrafficAPI();
let updateInterval = null;
let videoInterval = null;
let reconnectInterval = null;

// Initialize application
document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
});

async function initializeApp() {
    console.log('Initializing Traffic Management Frontend...');

    // Check backend connection (falls back cleanly to demo mode if offline)
    await checkConnection();

    // Load initial data immediately
    await refreshDashboard();
    await updateVideoFrame();

    // Start periodic updates
    startUpdates();

    // Start video stream
    startVideoStream();
}

/**
 * Check backend connection
 */
async function checkConnection() {
    const health = await api.healthCheck();
    if (health.demoMode) {
        updateConnectionStatus('demo');
        updateSystemStatus(health.statusMessage || 'Simulated Demo Mode');
    } else {
        updateConnectionStatus('connected');
        updateSystemStatus(health.statusMessage || 'Connected');
    }
    updateApiFooter();
    return health;
}

/**
 * Refresh status and roads together
 */
async function refreshDashboard() {
    await updateStatus();
    await updateRoads();
}

/**
 * Start periodic status updates
 */
function startUpdates() {
    // Update every 1 second
    updateInterval = setInterval(async () => {
        try {
            await refreshDashboard();
        } catch (error) {
            console.error('Error updating status:', error);
            updateConnectionStatus('disconnected');
        }
    }, 1000);

    // Periodically probe backend when running in demo mode so live backend auto-connects
    reconnectInterval = setInterval(async () => {
        if (api.isDemoMode) {
            await checkConnection();
        }
    }, 10000);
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
            // Silently handle video errors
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

        // Update total vehicles overlay
        if (Array.isArray(status.roadVehicleCounts) && status.roadVehicleCounts.length > 0) {
            const totalVehicles = status.roadVehicleCounts.reduce((a, b) => a + b, 0);
            document.getElementById('vehicleCount').textContent = totalVehicles;
        }

        // Update emergency status
        const emergencyEl = document.getElementById('emergencyStatus');
        if (status.emergencyActive) {
            emergencyEl.textContent = 'ACTIVE';
            emergencyEl.className = 'emergency-text';
        } else {
            emergencyEl.textContent = 'None';
            emergencyEl.className = 'normal';
        }

        // Update connection badge and system status
        updateConnectionStatus(api.isDemoMode ? 'demo' : 'connected');
        updateApiFooter();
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

        roads.forEach((road) => {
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

    // Spring Boot serializes boolean isGreen as "green"
    const isGreen = Boolean(road.isGreen ?? road.green);

    if (isGreen) {
        card.classList.add('active');
    }

    if (road.density === 'EMERGENCY') {
        card.classList.add('emergency');
    }

    const densityClass = `density-${String(road.density || 'LOW').toLowerCase()}`;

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
                    ${isGreen ? '<span class="green-indicator"></span>GREEN' : 'RED'}
                </span>
            </div>
            ${isGreen ? `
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
        if (frameData && frameData.image) {
            document.getElementById('videoFrame').src = frameData.image;
        }
    } catch (error) {
        // Silently handle video errors
    }
}

/**
 * Update connection status indicator
 */
function updateConnectionStatus(state) {
    const statusEl = document.getElementById('connectionStatus');
    if (state === 'connected') {
        statusEl.textContent = 'Connected';
        statusEl.className = 'status-badge connected';
    } else if (state === 'demo') {
        statusEl.textContent = 'Demo Mode';
        statusEl.className = 'status-badge demo';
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

/**
 * Update footer API URL indicator
 */
function updateApiFooter() {
    const apiUrlEl = document.getElementById('apiUrl');
    if (!apiUrlEl) return;
    apiUrlEl.textContent = api.isDemoMode
        ? `Demo Simulation (backend ${api.baseUrl} offline)`
        : api.baseUrl;
}

// Cleanup on page unload
window.addEventListener('beforeunload', () => {
    if (updateInterval) clearInterval(updateInterval);
    if (videoInterval) clearInterval(videoInterval);
    if (reconnectInterval) clearInterval(reconnectInterval);
});
