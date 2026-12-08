/**
 * Client-side simulated traffic engine for GitHub Pages / offline demo mode
 * and simulated intersection preview when no hardware camera is attached.
 */
class SimulatedTrafficEngine {
    constructor() {
        this.roadCounts = [7, 14, 4, 19];
        this.currentGreenRoad = 3;
        this.remainingTime = 20;
        this.emergencyActive = false;
        this.lastStepAt = Date.now();
        this.animationTick = 0;
        this.canvas = null;
        this.ctx = null;
    }

    classifyDensity(count) {
        if (count <= 5) return 'LOW';
        if (count <= 15) return 'MEDIUM';
        if (count <= 25) return 'HIGH';
        return 'EMERGENCY';
    }

    calculateGreenTime(density) {
        switch (density) {
            case 'LOW': return 10;
            case 'MEDIUM': return 20;
            case 'HIGH': return 30;
            case 'EMERGENCY': return 50;
            default: return 10;
        }
    }

    syncFromBackend(status) {
        if (!status || !Array.isArray(status.roadVehicleCounts) || status.roadVehicleCounts.length !== 4) {
            return;
        }
        this.roadCounts = status.roadVehicleCounts.slice();
        if (typeof status.currentGreenRoad === 'number') {
            this.currentGreenRoad = status.currentGreenRoad;
        }
        if (typeof status.remainingTime === 'number') {
            this.remainingTime = status.remainingTime;
        }
        this.emergencyActive = Boolean(status.emergencyActive);
    }

    stepIfNeeded() {
        const now = Date.now();
        if (now - this.lastStepAt < 1000) {
            return;
        }
        const elapsedSeconds = Math.floor((now - this.lastStepAt) / 1000);
        this.lastStepAt += elapsedSeconds * 1000;

        for (let s = 0; s < elapsedSeconds; s++) {
            this.remainingTime = Math.max(0, this.remainingTime - 1);

            // Gradually change vehicle counts: green road drains, waiting roads accumulate
            for (let i = 0; i < 4; i++) {
                if (i === this.currentGreenRoad) {
                    if (this.roadCounts[i] > 0 && Math.random() < 0.7) {
                        this.roadCounts[i] = Math.max(0, this.roadCounts[i] - 1);
                    }
                } else if (Math.random() < 0.45) {
                    const delta = Math.random() < 0.85 ? 1 : 2;
                    this.roadCounts[i] = Math.min(28, this.roadCounts[i] + delta);
                }
            }

            if (this.remainingTime <= 0) {
                let nextRoad = 0;
                for (let i = 1; i < 4; i++) {
                    if (this.roadCounts[i] > this.roadCounts[nextRoad]) {
                        nextRoad = i;
                    }
                }
                this.currentGreenRoad = nextRoad;
                const density = this.classifyDensity(this.roadCounts[nextRoad]);
                this.emergencyActive = density === 'EMERGENCY';
                this.remainingTime = this.calculateGreenTime(density);
            }
        }
    }

    getStatus() {
        this.stepIfNeeded();
        const densities = this.roadCounts.map((c) => this.classifyDensity(c));
        return {
            roadVehicleCounts: this.roadCounts.slice(),
            densities,
            currentGreenRoad: this.currentGreenRoad,
            remainingTime: this.remainingTime,
            emergencyActive: this.emergencyActive,
            statusMessage: 'Simulated Demo Mode (Frontend Simulation Active)'
        };
    }

    getRoads() {
        const status = this.getStatus();
        return status.roadVehicleCounts.map((count, idx) => {
            const isGreen = idx === status.currentGreenRoad;
            return {
                roadNumber: idx + 1,
                vehicleCount: count,
                density: status.densities[idx],
                green: isGreen,
                isGreen,
                greenTimeRemaining: isGreen ? status.remainingTime : 0
            };
        });
    }

    renderFrame(label = 'SIMULATED JUNCTION CAMERA') {
        if (!this.canvas && typeof document !== 'undefined') {
            this.canvas = document.createElement('canvas');
            this.canvas.width = 640;
            this.canvas.height = 360;
            this.ctx = this.canvas.getContext('2d');
        }
        if (!this.ctx) {
            return '';
        }

        const ctx = this.ctx;
        const w = this.canvas.width;
        const h = this.canvas.height;
        const cx = w / 2;
        const cy = h / 2;
        const roadHalf = 58;
        this.animationTick = (this.animationTick + 1) % 10000;

        // Background grass/terrain
        ctx.fillStyle = '#1b263b';
        ctx.fillRect(0, 0, w, h);

        // Roads
        ctx.fillStyle = '#2d3748';
        ctx.fillRect(cx - roadHalf, 0, roadHalf * 2, h);
        ctx.fillRect(0, cy - roadHalf, w, roadHalf * 2);

        // Intersection box
        ctx.fillStyle = '#374151';
        ctx.fillRect(cx - roadHalf, cy - roadHalf, roadHalf * 2, roadHalf * 2);

        // Dashed lane dividers
        ctx.strokeStyle = '#cbd5e0';
        ctx.lineWidth = 2;
        ctx.setLineDash([12, 10]);
        ctx.beginPath();
        ctx.moveTo(cx, 0);
        ctx.lineTo(cx, cy - roadHalf);
        ctx.moveTo(cx, cy + roadHalf);
        ctx.lineTo(cx, h);
        ctx.moveTo(0, cy);
        ctx.lineTo(cx - roadHalf, cy);
        ctx.moveTo(cx + roadHalf, cy);
        ctx.lineTo(w, cy);
        ctx.stroke();
        ctx.setLineDash([]);

        // Draw vehicles & detection boxes per road (Road 1=North, 2=East, 3=South, 4=West)
        const roadColors = ['#63b3ed', '#f6ad55', '#fc8181', '#b794f4'];
        for (let r = 0; r < 4; r++) {
            const count = Math.min(8, Math.max(0, this.roadCounts[r]));
            const isGreen = r === this.currentGreenRoad;
            const moveOffset = isGreen ? (this.animationTick * 3) % 110 : 0;

            for (let v = 0; v < count; v++) {
                let x = 0;
                let y = 0;
                let vw = 20;
                let vh = 12;

                if (r === 0) {
                    x = cx - 34;
                    y = (cy - roadHalf - 28) - v * 22 + moveOffset;
                    if (y > h) y -= h;
                    vw = 14;
                    vh = 22;
                } else if (r === 1) {
                    x = (cx + roadHalf + 16) + v * 26 - moveOffset;
                    if (x < -20) x += w;
                    y = cy - 32;
                    vw = 22;
                    vh = 14;
                } else if (r === 2) {
                    x = cx + 18;
                    y = (cy + roadHalf + 16) + v * 22 - moveOffset;
                    if (y < -20) y += h;
                    vw = 14;
                    vh = 22;
                } else {
                    x = (cx - roadHalf - 34) - v * 26 + moveOffset;
                    if (x > w) x -= w;
                    y = cy + 16;
                    vw = 22;
                    vh = 14;
                }

                // Vehicle body
                ctx.fillStyle = roadColors[r];
                ctx.fillRect(x, y, vw, vh);

                // Haar Cascade style bounding box
                ctx.strokeStyle = '#48bb78';
                ctx.lineWidth = 1.5;
                ctx.strokeRect(x - 2, y - 2, vw + 4, vh + 4);
            }

            // Traffic signal light near intersection corner
            const sigCoords = [
                [cx - roadHalf - 16, cy - roadHalf - 16],
                [cx + roadHalf + 16, cy - roadHalf - 16],
                [cx + roadHalf + 16, cy + roadHalf + 16],
                [cx - roadHalf - 16, cy + roadHalf + 16]
            ];
            const [sx, sy] = sigCoords[r];
            ctx.beginPath();
            ctx.arc(sx, sy, 8, 0, Math.PI * 2);
            ctx.fillStyle = isGreen ? '#48bb78' : '#f56565';
            ctx.fill();
            ctx.strokeStyle = '#fff';
            ctx.lineWidth = 1.5;
            ctx.stroke();

            // Road label
            ctx.fillStyle = '#e2e8f0';
            ctx.font = 'bold 12px Segoe UI, sans-serif';
            ctx.fillText(`R${r + 1}: ${this.roadCounts[r]}`, sx - 16, sy - 14);
        }

        // Top-right HUD badge
        ctx.fillStyle = 'rgba(0, 0, 0, 0.65)';
        ctx.fillRect(w - 235, 10, 225, 28);
        ctx.fillStyle = '#90cdf4';
        ctx.font = '600 12px Segoe UI, sans-serif';
        ctx.fillText(label, w - 225, 28);

        return this.canvas.toDataURL('image/jpeg', 0.85);
    }
}

/**
 * API Client for Traffic Management Backend (with automatic demo fallback)
 */
class TrafficAPI {
    constructor(baseUrl) {
        const configuredUrl = TrafficAPI.resolveBaseUrl(baseUrl);
        this.baseUrl = configuredUrl;
        this.isDemoMode = false;
        this.backendHasCamera = false;
        this.simulator = new SimulatedTrafficEngine();
    }

    static resolveBaseUrl(explicitUrl) {
        if (explicitUrl) {
            return explicitUrl.replace(/\/+$/, '');
        }
        if (typeof window !== 'undefined') {
            const params = new URLSearchParams(window.location.search);
            const paramApi = params.get('api');
            if (paramApi) {
                return paramApi.replace(/\/+$/, '');
            }
        }
        return 'http://localhost:8081/api';
    }

    async fetchJson(path, timeoutMs = 2000) {
        const controller = new AbortController();
        const timer = setTimeout(() => controller.abort(), timeoutMs);
        try {
            const response = await fetch(`${this.baseUrl}${path}`, {
                signal: controller.signal
            });
            if (!response.ok) {
                const err = new Error(`HTTP error! status: ${response.status}`);
                err.status = response.status;
                throw err;
            }
            return await response.json();
        } finally {
            clearTimeout(timer);
        }
    }

    /**
     * Health check
     */
    async healthCheck() {
        try {
            const data = await this.fetchJson('/traffic/health', 2000);
            this.isDemoMode = false;
            this.backendHasCamera = String(data.initialized) === 'true';
            return {
                ...data,
                demoMode: false,
                statusMessage: this.backendHasCamera
                    ? 'Connected (Live Camera)'
                    : 'Connected (Backend Simulated Mode)'
            };
        } catch (error) {
            this.isDemoMode = true;
            this.backendHasCamera = false;
            return {
                status: 'DEMO',
                service: 'Traffic Management System',
                initialized: 'false',
                demoMode: true,
                statusMessage: 'Simulated Demo Mode (Backend Offline)'
            };
        }
    }

    /**
     * Get current traffic status
     */
    async getStatus() {
        if (this.isDemoMode) {
            return this.simulator.getStatus();
        }
        try {
            const status = await this.fetchJson('/traffic/status', 2000);
            this.simulator.syncFromBackend(status);
            return status;
        } catch (error) {
            this.isDemoMode = true;
            this.backendHasCamera = false;
            return this.simulator.getStatus();
        }
    }

    /**
     * Get all roads information
     */
    async getRoads() {
        if (this.isDemoMode) {
            return this.simulator.getRoads();
        }
        try {
            return await this.fetchJson('/traffic/roads', 2000);
        } catch (error) {
            this.isDemoMode = true;
            this.backendHasCamera = false;
            return this.simulator.getRoads();
        }
    }

    /**
     * Get video frame (live camera when initialized, simulated canvas fallback otherwise)
     */
    async getVideoFrame() {
        if (this.isDemoMode || !this.backendHasCamera) {
            const label = this.isDemoMode ? 'DEMO MODE SIMULATION' : 'BACKEND SIMULATED FEED';
            return {
                image: this.simulator.renderFrame(label),
                simulated: true
            };
        }
        try {
            return await this.fetchJson('/video/frame', 2000);
        } catch (error) {
            return {
                image: this.simulator.renderFrame('SIMULATED CAMERA FALLBACK'),
                simulated: true
            };
        }
    }

    /**
     * Get vehicle count
     */
    async getVehicleCount() {
        if (this.isDemoMode) {
            const status = this.simulator.getStatus();
            const total = status.roadVehicleCounts.reduce((a, b) => a + b, 0);
            return { count: total, initialized: false };
        }
        return await this.fetchJson('/traffic/vehicle-count', 2000);
    }
}
