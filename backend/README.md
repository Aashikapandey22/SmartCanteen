# Smart Canteen Management System – Backend (Java Spring Boot)

This is the backend REST API service for the **Smart Canteen Management System**, built with Java 17/21, Spring Boot 3, Spring Data JPA, MySQL, and Spring Security with JWT authentication.

---

## 1. Files and Packages Created

```
backend/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── smartcanteen/
        │           ├── SmartCanteenApplication.java    # Main Entry Point & DB Seeder
        │           ├── config/
        │           │   ├── SecurityConfig.java         # Spring Security, PasswordEncoder, CORS, Role Filter
        │           │   └── OpenApiConfig.java          # Swagger OpenAPI 3.0 JWT Setup
        │           ├── controller/
        │           │   ├── AuthController.java         # Student Register, Student/Staff/Admin Login
        │           │   ├── FoodController.java         # Food CRUD, Veg/Non-Veg, Availability
        │           │   ├── CategoryController.java     # Category operations
        │           │   ├── CartController.java         # Cart operations for students
        │           │   ├── OrderController.java        # Place order, Track status, Order history
        │           │   ├── StaffController.java        # Staff order workflow & status update
        │           │   ├── AdminController.java        # Admin stats, student/staff management
        │           │   └── StudentController.java      # Student profile & update
        │           ├── dto/
        │           │   ├── request/                    # LoginRequest, StudentRegisterRequest, etc.
        │           │   └── response/                   # ApiResponse, AuthResponse, CartResponse, etc.
        │           ├── entity/
        │           │   ├── User.java                   # Joined inheritance user base
        │           │   ├── Student.java                # Student entity
        │           │   ├── Staff.java                  # Staff entity
        │           │   ├── Admin.java                  # Admin entity
        │           │   ├── FoodItem.java               # Food items with VEG/NON_VEG indicator
        │           │   ├── FoodCategory.java           # Categories (Breakfast, Lunch, Snacks, etc.)
        │           │   ├── Cart.java & CartItem.java   # Student shopping cart
        │           │   ├── Order.java & OrderItem.java # Orders with 6 status steps
        │           │   ├── FoodType.java               # VEG, NON_VEG
        │           │   ├── OrderStatus.java            # PENDING, CONFIRMED, PREPARING, READY_FOR_PICKUP, COMPLETED, CANCELLED
        │           │   └── Role.java                   # STUDENT, STAFF, ADMIN
        │           ├── exception/
        │           │   ├── GlobalExceptionHandler.java # Uniform REST error handling
        │           │   ├── ResourceNotFoundException.java
        │           │   └── BadRequestException.java
        │           ├── repository/                     # Spring Data JPA repositories
        │           ├── security/
        │           │   ├── JwtUtils.java               # JWT creation, claims and verification
        │           │   └── JwtAuthenticationFilter.java# Per-request bearer token extractor
        │           └── service/                        # Service Interfaces and Implementations
        │               ├── AuthService.java & AuthServiceImpl.java
        │               ├── FoodService.java & FoodServiceImpl.java
        │               ├── CartService.java & CartServiceImpl.java
        │               └── OrderService.java & OrderServiceImpl.java
        └── resources/
            └── application.properties                  # MySQL and JWT config
```

---

## 2. How to Configure MySQL

1. Install MySQL Server 8.0+ on your system.
2. Start MySQL service and create the database:
   ```sql
   CREATE DATABASE smart_canteen_db;
   ```
3. Open `backend/src/main/resources/application.properties` and verify your credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/smart_canteen_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```

---

## 3. How to Run the Spring Boot Backend

Using Maven:
```bash
cd backend
mvn clean spring-boot:run
```
Or build the JAR:
```bash
mvn clean package -DskipTests
java -jar target/smart-canteen-backend-1.0.0.jar
```

The server runs on **`http://localhost:8080`**.

Default seeded accounts created on startup:
- **Admin**: `admin@canteen.com` / `admin123`
- **Staff**: `staff@canteen.com` / `staff123`

---

## 4. All Available API Endpoints

### Authentication & Registration
- `POST /api/auth/student/register` – Register student account
- `POST /api/auth/student/login` – Student login (returns JWT token)
- `POST /api/auth/staff/login` – Canteen staff login
- `POST /api/auth/admin/login` – Admin login

### Food & Categories
- `GET /api/foods` – View all foods (supports `?foodType=VEG`, `?foodType=NON_VEG`, `?category=Lunch`, `?search=burger`)
- `GET /api/foods/{id}` – View food details
- `GET /api/foods/search?name={name}` – Search food by name
- `POST /api/foods` *(Admin)* – Add new food
- `PUT /api/foods/{id}` *(Admin)* – Update food
- `DELETE /api/foods/{id}` *(Admin)* – Delete food
- `PATCH /api/foods/{id}/availability?isAvailable=true|false` *(Staff/Admin)* – Toggle availability
- `GET /api/categories` – Get food categories
- `POST /api/categories` *(Admin)* – Add new category

### Shopping Cart (Student Only)
- `GET /api/cart` – View active cart with items and total calculation
- `POST /api/cart/items` – Add item to cart `{"foodItemId": 1, "quantity": 2}`
- `PUT /api/cart/items/{foodItemId}?quantity=3` – Update item quantity
- `DELETE /api/cart/items/{foodItemId}` – Remove item
- `DELETE /api/cart/clear` – Clear student cart

### Order Management
- `POST /api/orders/place` *(Student)* – Convert cart to order `{"pickupTime": "12:30 PM", "specialInstructions": "Extra spicy"}`
- `GET /api/orders/{id}` – Order details by ID
- `GET /api/orders/number/{orderNumber}` – Order tracking by Order Number (e.g. `ORD-849201`)
- `GET /api/orders/my-orders` *(Student)* – Student's order history
- `GET /api/orders` *(Staff/Admin)* – All orders (supports `?status=PENDING`, etc.)
- `PATCH /api/orders/{id}/status?status=CONFIRMED|PREPARING|READY_FOR_PICKUP|COMPLETED|CANCELLED` *(Staff/Admin)*
- `PATCH /api/orders/{id}/cancel` *(Student)* – Cancel order

### Canteen Staff Module
- `GET /api/staff/orders/incoming` – Incoming pending orders
- `GET /api/staff/orders/preparing` – Orders in preparation
- `GET /api/staff/orders/completed` – Finished orders
- `PATCH /api/staff/orders/{id}/status` – Update progress
- `PATCH /api/staff/foods/{id}/availability` – Manage inventory availability

### Admin Module
- `GET /api/admin/dashboard` – Overall statistics (Orders, Revenue, Veg/Non-Veg stats)
- `GET /api/admin/students` – List registered students
- `GET /api/admin/staff` – List staff members
- `POST /api/admin/staff` – Create staff account
- `DELETE /api/admin/users/{id}` – Delete account

---

## 5. How to Test APIs Using Swagger or Postman

### Interactive Swagger UI:
Open your browser at:
```
http://localhost:8080/swagger-ui.html
```
1. Call `POST /api/auth/student/login` or `POST /api/auth/admin/login` to obtain the JWT token.
2. Click the green **Authorize** button at the top right of the Swagger interface.
3. Enter `Bearer <token>` and click Authorize.
4. Execute any protected student, staff or admin endpoints!

---

## 6. How to Connect the AngularJS Frontend with the Backend

In `frontend/js/services/apiService.js`:
1. Change `USE_MOCK = false`.
2. Ensure `API_BASE_URL = 'http://localhost:8080/api'`.
3. The AngularJS `apiService` automatically sends the `Authorization: Bearer <token>` header with every `$http` call when logged in.
