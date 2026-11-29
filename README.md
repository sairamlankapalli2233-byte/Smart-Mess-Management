# SmartMess — Smart College Mess Management System

**"Good Food. Happy Students. Smarter Campus."**

SmartMess is a full-stack Java Spring Boot web application built with Spring MVC, Spring Security, Spring Data JPA / Hibernate, MySQL, Thymeleaf, Bootstrap 5, Bootstrap Icons, and Chart.js.

---

## Features

### Student Portal
- Secure registration & BCrypt-authenticated login
- Student Dashboard with today's 4 meals (Breakfast, Lunch, Snacks, Dinner), timings, special food alerts, average mess rating, and quick actions
- Daily & Monday–Sunday Weekly Menu with today's highlight
- Meal Attendance marking before configurable daily cutoff deadlines (duplicate entries prevented at both service & DB levels)
- 1–5 Star Food Rating & Feedback across Taste, Food Quality, Quantity, Cleanliness, and Overall Rating
- Complaint submission with optional image evidence upload and live status tracking (`Pending`, `In Progress`, `Resolved`)
- Campus Announcements & Student Profile management (including password update)

### Admin Console
- KPI Dashboard (Total Students, Today's Breakfast/Lunch/Dinner counts, Total & Pending Complaints, Avg Rating, Food Waste Today) + 4 interactive Chart.js analytics charts
- Full CRUD Menu Management with search, meal filter, date filter, pagination, special menu indicators, and image upload
- Student Account Management (search, department filter, enable/disable, delete)
- Feedback & Ratings analytics (most liked & least rated food, category radar & meal bar charts)
- Complaint Resolution Workflow with status transitions, photo inspection, and admin responses
- Priority-tagged Announcements with expiry dates
- Meal Attendance monitoring & expected meal counts
- Food Waste Tracking (Daily, Weekly, Monthly KPIs + trend charts)
- Reports page with printable summary and live CSV exports (`Attendance`, `Feedback`, `Complaints`, `Food Waste`)
- Configurable Mess Settings & Attendance Cutoff Deadlines

---

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.3.5, Spring MVC, Spring Security 6, Spring Data JPA / Hibernate, Bean Validation
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js 4.4
- **Database:** MySQL 8
- **Build Tool:** Maven

---

## Prerequisites & Setup Guide

### 1. Install Java (JDK 17 or 21)
- Download and install **Eclipse Temurin JDK 21** (or JDK 17+) from [adoptium.net](https://adoptium.net/).
- Verify installation:
  ```bash
  java -version
  ```

### 2. Install MySQL 8
- Download and install **MySQL Community Server 8.0** from [dev.mysql.com](https://dev.mysql.com/downloads/mysql/).
- Ensure the `MySQL80` Windows service (or `mysqld` daemon) is running.

### 3. Create the Database
Open MySQL Workbench or MySQL CLI and run:
```sql
CREATE DATABASE IF NOT EXISTS smartmess_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
*(Note: `application.properties` also includes `createDatabaseIfNotExist=true`, so MySQL will auto-create `smartmess_db` if the user has privileges.)*

### 4. Configure Database Credentials
Open `src/main/resources/application.properties` and update your MySQL credentials, or set environment variables:
```properties
spring.datasource.url=${SMARTMESS_DB_URL:jdbc:mysql://localhost:3306/smartmess_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata}
spring.datasource.username=${SMARTMESS_DB_USER:root}
spring.datasource.password=${SMARTMESS_DB_PASS:root}
```
PowerShell example before running:
```powershell
$env:SMARTMESS_DB_USER="root"
$env:SMARTMESS_DB_PASS="your_mysql_password"
```

### 5. Open in IntelliJ IDEA or VS Code
- **IntelliJ IDEA:** `File -> Open` and select the `pom.xml` file (choose *Open as Project*).
- **VS Code:** Open the folder and install the *Extension Pack for Java* + *Spring Boot Extension Pack*.

### 6. Run the Application
From the project root:
```bash
mvn spring-boot:run
```
Or run `SmartMessApplication.java` directly from your IDE.

*(Optional quick preview without MySQL password: `mvn spring-boot:run "-Dspring-boot.run.profiles=demo"`)*

### 7. Open in Browser
Visit: **http://localhost:8080**

---

## Default Local Development Credentials
On first startup (`smartmess.seed.enabled=true`), `DataInitializer` seeds sample menus, announcements, feedback, complaints, attendance, waste records, and demo accounts:

| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@smartmess.edu` | `Admin@123` |
| **Student** | `student@smartmess.edu` | `Student@123` |

> **Security Note:** Always change the default admin password and configure `smartmess.default.admin.password` via environment variables before deploying to production.
