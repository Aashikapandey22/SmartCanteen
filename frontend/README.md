# Smart Canteen Management System – Frontend (AngularJS 1.x)

A modern, responsive, and professional frontend for the **Smart Canteen Management System**, built strictly adhering to **AngularJS 1.x**, HTML5, CSS3, and JavaScript.

---

## 1. Project Structure

```
frontend/
├── index.html                   # Master Single-Page-Application shell
├── _redirects                   # Netlify SPA route fallback rules
├── netlify.toml                 # Netlify deployment configuration
├── css/
│   └── style.css                # Custom theme (Orange/Dark Grey, Veg/Non-Veg indicators)
├── js/
│   ├── config.js                # Environment configuration (API_BASE_URL & USE_MOCK toggle)
│   ├── app.js                   # Main AngularJS module & ngRoute configuration
│   ├── services/
│   │   ├── apiService.js        # API service layer with backend integration & fallback
│   │   ├── authService.js       # JWT storage & user role authentication
│   │   └── cartService.js       # Backend-synced shopping cart with offline fallback
│   └── controllers/
│       ├── mainController.js    # Home, Menu, Food Details, Contact
│       ├── studentController.js # Student Auth, Dashboard, Cart, Checkout, Order Tracking (10s polling)
│       └── staffAdminController.js # Kitchen Staff dashboard & Admin management
├── views/                       # Modular view templates
└── README.md                    # This documentation file
```

---

## 2. Netlify Deployment Guide

The frontend is ready for immediate deployment on Netlify as an independent Single-Page Application (SPA).

### Step 1: Push Changes to GitHub
Ensure all frontend files (including `_redirects`, `netlify.toml`, and `js/config.js`) are committed and pushed to your GitHub repository:
```bash
git add .
git commit -m "Prepare frontend for Netlify deployment"
git push origin main
```

### Step 2: Create a New Site on Netlify
1. Log into your [Netlify](https://www.netlify.com/) account.
2. Click **"Add new site"** &rarr; **"Import an existing project"**.
3. Choose **GitHub** and authorize access to your repository:
   `https://github.com/Aashikapandey22/SmartCanteen.git`

### Step 3: Configure Build & Deploy Settings
In the Netlify configuration screen, enter the following settings:
- **Base directory:** `frontend`
- **Build command:** *(Leave blank — this is a client-side SPA that requires no build step)*
- **Publish directory:** `.` (or `frontend` if deploying from repo root)

Netlify automatically detects `netlify.toml` and `_redirects` to route all page requests to `index.html` so AngularJS hash routes (`#/menu`, `#/cart`, `#/student/dashboard`, etc.) work seamlessly.

### Step 4: Connect to Your Deployed Backend
Once your Spring Boot backend is deployed on Render (e.g., `https://smartcanteen-backend.onrender.com`):
1. Open `frontend/js/config.js`.
2. Update `API_BASE_URL` with your Render backend URL:
   ```javascript
   window.APP_CONFIG = {
     API_BASE_URL: 'https://smartcanteen-backend.onrender.com/api',
     USE_MOCK: false
   };
   ```
3. Commit and push:
   ```bash
   git add frontend/js/config.js
   git commit -m "Configure production backend URL"
   git push origin main
   ```
Netlify will automatically trigger a new deployment within seconds.

---

## 3. Local Development

To run the frontend locally using Python:
```bash
cd frontend
python3 -m http.server 8000
```
Open **`http://localhost:8000`** in your browser.
