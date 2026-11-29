# Smart Canteen Management System – Backend (Java Spring Boot)

This is the backend REST API service for the **Smart Canteen Management System**, built with Java 17, Spring Boot 3, Spring Data JPA, MySQL, and Spring Security with JWT authentication.

---

## 1. Project Structure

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
        │           │   ├── SecurityConfig.java         # Dynamic CORS, BCrypt, Stateless JWT
        │           │   └── OpenApiConfig.java          # Swagger OpenAPI 3.0 JWT Setup
        │           ├── controller/
        │           │   ├── HealthController.java       # GET /api/health (Render health probe)
        │           │   ├── AuthController.java         # Registration & Role-based login
        │           │   ├── FoodController.java         # Food CRUD, Veg/Non-Veg, Availability
        │           │   ├── CategoryController.java     # Category operations
        │           │   ├── CartController.java         # Student cart operations
        │           │   ├── OrderController.java        # Place order, Track status, Order history
        │           │   ├── StaffController.java        # Kitchen order workflow & status update
        │           │   ├── AdminController.java        # Admin stats, student/staff management
        │           │   └── StudentController.java      # Student profile & update
        │           ├── dto/                            # Requests & Responses
        │           ├── entity/                         # JPA Entities (User, FoodItem, Order, etc.)
        │           ├── exception/                      # Global exception handler
        │           ├── repository/                     # Spring Data JPA repositories
        │           ├── security/                       # JwtUtils & JwtAuthenticationFilter
        │           └── service/                        # Service Interfaces and Implementations
        └── resources/
            └── application.properties                  # Environment variable backed config
```

---

## 2. Render Deployment Guide (Docker)

The backend is configured for deployment as a Docker Web Service on [Render](https://render.com/).

### Step 1: Set Up MySQL Database
Render does not offer native MySQL, so you can use any managed cloud MySQL service:
- [Aiven for MySQL](https://aiven.io/mysql) (Free tier available)
- [Railway MySQL](https://railway.app/)
- [Clever Cloud MySQL](https://www.clever-cloud.com/)
- [AWS RDS MySQL](https://aws.amazon.com/rds/)

Once created, obtain your MySQL credentials:
- **Host**: e.g., `mysql-xxxxx.aivencloud.com`
- **Port**: e.g., `3306`
- **Database Name**: `smart_canteen_db`
- **Username**: e.g., `avnadmin`
- **Password**: e.g., `your_secure_password`

Create the database schema if needed:
```sql
CREATE DATABASE smart_canteen_db;
```

---

### Step 2: Create a Web Service on Render
1. Log in to [Render](https://render.com/).
2. Click **"New +"** &rarr; **"Web Service"**.
3. Connect your GitHub repository:
   `https://github.com/Aashikapandey22/SmartCanteen.git`
4. Configure the Web Service:
   - **Name:** `smartcanteen-backend`
   - **Region:** Choose the region closest to your MySQL database
   - **Language / Runtime:** `Docker`
   - **Docker Context Directory:** `backend`
   - **Dockerfile Path:** `backend/Dockerfile` (or `Dockerfile` if building from `backend` context)
   - **Health Check Path:** `/api/health`

---

### Step 3: Configure Environment Variables on Render
Under the **Environment Variables** tab of your Render service, add the following variables:

| Key | Example Value | Description |
| :--- | :--- | :--- |
| `PORT` | `10000` | Port Render routes traffic to (default is 10000) |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://host:port/smart_canteen_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true` | Cloud MySQL Connection URL |
| `SPRING_DATASOURCE_USERNAME` | `avnadmin` | MySQL Username |
| `SPRING_DATASOURCE_PASSWORD` | `your_secret_password` | MySQL Password |
| `JWT_SECRET` | `404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970` | 256-bit Hex JWT Key |
| `APP_CORS_ALLOWED_ORIGINS` | `https://smart-canteen12.netlify.app,http://localhost:8000` | Netlify frontend URL & local origin |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Auto-create/update tables |

*Note: Render automatically injects the `PORT` environment variable, and `application.properties` reads `${PORT:8080}` dynamically.*

---

## 3. Verify Health & APIs

Once Render finishes deploying:
1. Open the health check:
   ```
   https://smartcanteen-backend.onrender.com/api/health
   ```
   *Expected Response:* `{"status": "UP", "service": "smart-canteen-backend", ...}`
2. Open Swagger UI:
   ```
   https://smartcanteen-backend.onrender.com/swagger-ui.html
   ```
