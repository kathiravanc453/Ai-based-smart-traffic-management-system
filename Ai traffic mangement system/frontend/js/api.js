/**
 * API Client for Traffic Management Backend
 */
class TrafficAPI {
    constructor(baseUrl = 'http://localhost:8090/api') {
        this.baseUrl = baseUrl;
    }
    
    /**
     * Get current traffic status
     */
    async getStatus() {
        try {
            const response = await fetch(`${this.baseUrl}/traffic/status`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Error fetching status:', error);
            throw error;
        }
    }
    
    /**
     * Get all roads information
     */
    async getRoads() {
        try {
            const response = await fetch(`${this.baseUrl}/traffic/roads`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Error fetching roads:', error);
            throw error;
        }
    }
    
    /**
     * Get video frame
     */
    async getVideoFrame() {
        try {
            const response = await fetch(`${this.baseUrl}/video/frame`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Error fetching video frame:', error);
            throw error;
        }
    }
    
    /**
     * Get vehicle count
     */
    async getVehicleCount() {
        try {
            const response = await fetch(`${this.baseUrl}/traffic/vehicle-count`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Error fetching vehicle count:', error);
            throw error;
        }
    }
    
    /**
     * Health check
     */
    async healthCheck() {
        try {
            const response = await fetch(`${this.baseUrl}/traffic/health`);
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('Error in health check:', error);
            throw error;
        }
    }
}
