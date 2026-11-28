// Smart Canteen Frontend Runtime Environment Configuration
// In production on Netlify, update API_BASE_URL to point to your deployed backend (e.g., https://smartcanteen-backend.onrender.com/api)
window.APP_CONFIG = {
  // If set, this overrides default API base URL
  API_BASE_URL: (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1')
    ? 'http://localhost:8080/api'
    : 'https://smartcanteen-backend.onrender.com/api',
  
  // Set to false when connecting to live Spring Boot backend
  USE_MOCK: (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1')
};
