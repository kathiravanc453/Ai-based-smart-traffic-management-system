# Frontend - AI Traffic Management System

This is the **frontend** web application for the AI Traffic Management System.

## Quick Start

1. **Ensure backend is running** on `http://localhost:8080`
2. **Open `index.html`** in your web browser
   - Or use a local web server (recommended):
     ```bash
     python -m http.server 3000
     # Then open: http://localhost:3000
     ```

## Structure

```
frontend/
├── index.html          # Main HTML page
├── css/
│   └── styles.css     # Styling and layout
└── js/
    ├── api.js         # API client for backend communication
    └── app.js         # Main application logic
```

## Features

- **Live Video Feed**: Displays camera feed from backend
- **Real-time Updates**: Automatically refreshes traffic status
- **Road Information**: Shows all 4 roads with vehicle counts and density
- **Visual Indicators**: Color-coded density levels and active road highlighting
- **Emergency Alerts**: Visual indicators for emergency situations

## Configuration

### Change Backend URL

Edit `js/api.js`:
```javascript
constructor(baseUrl = 'http://localhost:8080/api') {
    this.baseUrl = baseUrl;  // Change this
}
```

### Adjust Update Frequency

Edit `js/app.js`:
```javascript
// Status updates (default: 1000ms = 1 second)
setInterval(async () => { ... }, 1000);

// Video updates (default: 100ms = 10 FPS)
setInterval(async () => { ... }, 100);
```

## Browser Compatibility

- Chrome/Edge (recommended)
- Firefox
- Safari
- Opera

## No Build Required

This is a pure HTML/CSS/JavaScript application - no build tools or compilation needed!
