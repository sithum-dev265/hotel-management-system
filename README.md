# 🏨 Ocean View Resort - Hotel Management System

A complete Java Web Application for hotel management built with Java Servlets, MySQL, Tomcat & Bootstrap.

## 🚀 Setup & Run Instructions

### Prerequisites
- **JDK 17+** (Project uses Java 17)
- **Apache Tomcat 10.x** (Jakarta Servlet 5.0 compatible)
- **MySQL 8.0+**
- **Maven 3.6+**
- **IntelliJ IDEA** (Ultimate recommended for Tomcat support)

---

### Step 1: Database Setup
1. Open MySQL Workbench or CLI
2. Run:
```sql
CREATE DATABASE ocean_view_resort CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Step 2: Configure Database Password
Open: `src/main/java/com/oceanview/util/DatabaseConnection.java`
Change `PASSWORD = "password"` to your MySQL root password.

### Step 3: Open in IntelliJ IDEA
1. File → Open → Select the `OceanViewResort` folder
2. IntelliJ will detect Maven and download dependencies automatically

### Step 4: Configure Tomcat in IntelliJ
1. Run → Edit Configurations → + → Tomcat Server → Local
2. Click "Configure" → Set Tomcat installation directory
3. Under "Deployment" tab → + → Artifact → `OceanViewResort:war exploded`
4. Set Application context to `/OceanViewResort`

### Step 5: Build & Run
1. Build → Build Artifacts → OceanViewResort:war
2. Click Run (green play button)
3. Open browser: `http://localhost:8080/OceanViewResort`

---

## 🔐 Default Login Credentials
| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `Admin@123` |
| Staff | `staff01` | `Staff@123` |

---

## 📐 Design Patterns Used

| Pattern | Where Used | Purpose |
|---------|-----------|---------|
| **Singleton** | `DatabaseConnection.java` | Single DB connection instance |
| **Observer** | `ReservationNotificationObserver.java` | Notification on reservation events |
| **Factory** | `RoomFactory.java` | Create room objects by type |
| **Builder** | `ReservationBuilder.java` | Step-by-step reservation construction |
| **Strategy** | `BillingStrategy.java` | Dynamic billing/discount calculation |

---

## 🏗️ Architecture
- **Presentation Layer**: HTML, CSS (Bootstrap 5), JavaScript
- **Service Layer**: Java Servlets (REST-like API at `/api/*`)
- **Business Logic Layer**: Service classes + Design Patterns
- **Data Access Layer**: DAO classes
- **Database Layer**: MySQL

## 📋 Features
- ✅ User Authentication (Login/Register/Logout)
- ✅ Role-based access (Admin, Staff, Guest)
- ✅ Room booking with date validation
- ✅ Bill calculation with discount strategies
- ✅ PDF bill generation & printing
- ✅ Admin: User management
- ✅ Admin/Staff: Check-in/Check-out management
- ✅ Room management
- ✅ Reservation search
- ✅ Help section

