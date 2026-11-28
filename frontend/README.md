# Smart Canteen Management System – Frontend (AngularJS 1.x)

A modern, responsive, and professional frontend for the **Smart Canteen Management System**, built strictly adhering to **AngularJS 1.x**, HTML5, CSS3, and JavaScript.

---

## 1. Files Created in Frontend

```
frontend/
├── index.html                   # Master Single-Page-Application shell (Navbar, Viewport, Toast, Footer)
├── README.md                    # Detailed frontend documentation
├── css/
│   └── style.css                # Custom modern styles (Orange/Dark Grey theme, Veg/Non-Veg indicators)
├── js/
│   ├── app.js                   # Main AngularJS module & ngRoute configuration
│   ├── services/
│   │   ├── apiService.js        # API service layer (mock & Spring Boot switch, foods, orders, stats)
│   │   ├── authService.js       # Authentication service (JWT storage, role management)
│   │   └── cartService.js       # Shopping cart operations with LocalStorage persistence
│   └── controllers/
│       ├── mainController.js    # Home, Menu, Food Details, Contact controllers
│       ├── studentController.js # Student Auth, Dashboard, Cart, Checkout, Tracking, Profile
│       └── staffAdminController.js # Kitchen Staff dashboard & Admin management panel
├── views/
│   ├── home.html                # Landing page with banner, offers, popular items
│   ├── menu.html                # Food menu with 🟢 VEG, 🔴 NON-VEG & ALL filters, categories, search
│   ├── food-details.html        # Individual food page with prep time, qty increment/decrement
│   ├── about.html               # About Canteen, mission and hygiene guarantees
│   ├── contact.html             # Feedback and contact details
│   ├── student-login.html       # Student sign-in
│   ├── student-register.html    # Student registration
│   ├── student-dashboard.html   # Student dashboard with stats, recent orders & quick order
│   ├── student-profile.html     # Profile viewing & updating
│   ├── cart.html                # Shopping cart with quantity modification and removal
│   ├── checkout.html            # Checkout with pickup time selection and order summary
│   ├── my-orders.html           # Full student order history
│   ├── order-tracking.html      # 5-step status timeline (Pending -> Completed)
│   ├── staff-login.html         # Kitchen staff sign-in
│   ├── staff-dashboard.html     # Kitchen incoming/preparing/completed orders & stock toggling
│   ├── admin-login.html         # Administrator login
│   └── admin-dashboard.html     # Admin statistics, Food Item CRUD with Veg/Non-Veg selector, Sales
└── assets/
    └── images/                  # Image assets
```

---

## 2. How to Run the Frontend

Since this is a client-side Single-Page-Application (AngularJS 1.x), it can be run using any lightweight HTTP server:

### Option A: Using Python 3 (Quickest)
```bash
cd frontend
python3 -m http.server 8000
```
Open **`http://localhost:8000`** in any browser.

### Option B: Using Node `http-server` or `live-server`
```bash
cd frontend
npx http-server -p 8000 -c-1
```

### Option C: VS Code Live Server
Right-click on `frontend/index.html` and choose **"Open with Live Server"**.

---

## 3. How to Test Student, Staff, and Admin Modules

### 🟢 Testing Student Module:
1. Navigate to **Menu** (`#/menu`):
   - Click the **VEG 🟢** filter to view only vegetarian items (Veg Biryani, Masala Dosa, French Fries, etc.).
   - Click the **NON-VEG 🔴** filter to view only non-vegetarian items (Chicken Biryani, Chicken Burger, Egg Roll, etc.).
   - Click **ALL** to view everything.
   - Use the search bar to find food (e.g. "sandwich").
2. Click **Add to Cart** or click a card to open **Food Details**.
3. Go to **Shopping Cart** (`#/cart`) — increase/decrease quantity, view taxes and total.
4. Click **Proceed to Checkout** (`#/checkout`):
   - Select a pickup time slot (e.g., *15-20 Mins (Earliest)* or *12:30 PM*).
   - Click **Place Order Now**.
5. You will be redirected to the **Order Tracking** screen with an interactive 5-step timeline (`Pending` -> `Confirmed` -> `Preparing` -> `Ready for Pickup` -> `Completed`).
6. Visit **Student Dashboard** (`#/student/dashboard`) to view your total and active order stats and quick-order favorites.

### 👨‍🍳 Testing Staff Module:
1. Go to **Staff Portal** (`#/staff/login`).
2. Log in using `staff@canteen.com` (any password in mock mode).
3. In the **Kitchen Panel**:
   - View **Incoming Orders** and click **Start Preparing**.
   - Under **Preparing Orders**, mark food as **Ready for Pickup**.
   - Under **Manage Food Stock**, toggle items between **In Stock** and **Sold Out**.

### 🛠️ Testing Admin Module:
1. Go to **Admin Portal** (`#/admin/login`).
2. Log in using `admin@canteen.com` (any password in mock mode).
3. In the **Admin Panel**:
   - **Overview**: View total students, total orders, and total revenue.
   - **Manage Food Items**: Click **Add New Food Item**, select **VEG 🟢** or **NON_VEG 🔴**, set price and category, and save. Edit and delete items live.
   - **Food Categories**: Add new categories.
   - **Sales Reports**: Inspect financial metrics and dietary breakdowns.

---

## 4. How to Connect Spring Boot APIs Later

The frontend is already configured with a clean API service layer ready for Spring Boot:
1. Open `frontend/js/services/apiService.js`.
2. Change:
   ```javascript
   .constant('API_CONFIG', {
     BASE_URL: 'http://localhost:8080/api',
     USE_MOCK: false  // << Switch from true to false
   })
   ```
3. Start the Spring Boot backend on `http://localhost:8080`.
4. The frontend will now communicate directly with your Spring Boot REST APIs using the `Authorization: Bearer <token>` header generated on login.
