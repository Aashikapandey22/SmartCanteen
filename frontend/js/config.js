// Smart Canteen Frontend Runtime Environment Configuration
// In production on Netlify, API_BASE_URL points to the live deployed Render backend
window.APP_CONFIG = {
  // Centralized backend API URL
  API_BASE_URL: (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1')
    ? 'http://localhost:8080/api'
    : 'https://smartcanteen-teg3.onrender.com/api',
  
  // Set to false to use real Spring Boot backend in production
  USE_MOCK: false
};
