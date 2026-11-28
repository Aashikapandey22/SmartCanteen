# Smart Canteen Management System

A full-stack, enterprise-grade architecture for university and corporate canteens. Built with an **AngularJS 1.x** Single-Page Application (SPA) frontend and a **Java 17 / Spring Boot 3** REST API backend with MySQL and JWT security.

---

## Project Structure

```
Smart-Canteen-Management-System/
│
├── frontend/                     # AngularJS 1.x Single-Page Application
│   ├── index.html                # Main SPA page
│   ├── css/
│   │   └── style.css             # Responsive theme (Orange, Dark Grey, Veg/Non-Veg indicators)
│   ├── js/
│   │   ├── app.js                # App routing & configurations
│   │   ├── services/
│   │   │   ├── apiService.js     # API & Mock data abstraction layer
│   │   │   ├── authService.js    # Authentication & Session management
│   │   │   └── cartService.js    # Cart calculations & LocalStorage sync
│   │   └── controllers/
│   │       ├── mainController.js # Home, Menu, Details, Contact
│   │       ├── studentController.js # Student Auth, Dashboard, Cart, Checkout, Tracking
│   │       └── staffAdminController.js # Staff Kitchen panel & Admin management
│   ├── views/                    # Modular HTML view templates
│   ├── assets/                   # Images and static assets
│   └── README.md                 # Frontend documentation & testing guide
│
├── backend/                      # Java Spring Boot 3 REST API Service
│   ├── pom.xml                   # Maven dependencies (Spring Boot, JPA, Security, MySQL, JWT, Swagger)
│   ├── src/
│   │   └── main/
│   │       ├── java/com/smartcanteen/
│   │       │   ├── controller/   # Auth, Food, Category, Cart, Order, Staff, Admin, Student
│   │       │   ├── service/      # Interfaces & implementations
│   │       │   ├── repository/   # Spring Data JPA repositories
│   │       │   ├── entity/       # User, Student, Staff, Admin, FoodItem, Cart, Order, etc.
│   │       │   ├── dto/          # Requests & Responses
│   │       │   ├── config/       # SecurityConfig (CORS, JWT filter) & OpenApiConfig (Swagger)
│   │       │   ├── security/     # JwtUtils & JwtAuthenticationFilter
│   │       │   └── exception/    # Global exception handler & custom exceptions
│   │       └── resources/
│   │           └── application.properties # Database & JWT settings
│   └── README.md                 # Backend setup, API endpoints & MySQL guide
│
└── README.md                     # Master project guide
```

---

## Key Highlights

1. **Strict Pure Veg 🟢 and Non-Veg 🔴 Segmentation**:
   - Universal dietary indicators on cards, food details, cart, kitchen tickets, and admin CRUD.
   - Separate API and UI filters for `ALL`, `VEG`, and `NON_VEG`.
2. **Complete Role-Based Modules**:
   - **Student Module**: Registration, login, dashboard, food details, shopping cart, pickup slot selection, 5-step order tracking timeline, and profile editing.
   - **Canteen Staff Module**: Live kitchen panel tracking incoming, preparing, and completed orders, plus food availability toggling.
   - **Admin Module**: Statistics overview, total revenue, student/staff management, and full food item CRUD with Veg/Non-Veg configuration.
3. **Seamless Frontend-Backend Synergy**:
   - Frontend is pre-equipped with an `apiService.js` that seamlessly toggles between mock testing and production Spring Boot backend.
