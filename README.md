# 🚀 SkillDzire Java Projects Portfolio

A production-grade, original collection of 3 Java projects covering desktop GUI development, enterprise Spring Boot REST APIs, and database connectivity.

---

## 📂 Project Catalog

| # | Project Name | Type | Tech Stack | Architecture / Highlights |
|---|--------------|------|------------|---------------------------|
| 1 | [ExpenseTracker](./ExpenseTracker) | Desktop GUI | Java Swing, AWT, Flat Look & Feel, CSV Persistence | Multi-card dashboard, real-time balance computation, category analytics, transaction history |
| 2 | [EmployeeManagementSystem](./EmployeeManagementSystem) | Enterprise Web API | Spring Boot 3.2.5, Spring Security, JWT, JPA / Hibernate, MySQL, OpenAPI / Swagger | Enterprise RESTful service, role-based access control (RBAC), DTO mapping, pagination & sorting |
| 3 | [StudentManagementSystem](./StudentManagementSystem) | Console / CLI | Core Java, JDBC, DAO Pattern, MySQL, ANSI Box UI | Clean CLI box-drawing tables, full CRUD, PreparedStatement security, connection pooling |

---

## 🛠️ Prerequisites & Setup

- **Java Development Kit**: JDK 17+ (Tested on JDK 21 & JDK 27)
- **Build Tool**: Apache Maven 3.8+ (for Spring Boot project)
- **Database**: MySQL 8.0+ (for Employee and Student Management systems)

---

## 🚀 Running Each Project

### 1. Expense Tracker (Desktop Swing)
```bash
cd ExpenseTracker
javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
java -cp out com.skilldzire.expensetracker.ExpenseTracker
```

### 2. Employee Management System (Spring Boot 3)
```bash
cd EmployeeManagementSystem
mvn clean spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### 3. Student Management System (Console JDBC)
```bash
cd StudentManagementSystem
# Ensure MySQL is running and schema.sql is executed
javac -cp "lib/*" -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
java -cp "out;lib/*" com.skilldzire.studentmgmt.StudentManagementSystem
```

---

## 📜 License
This repository is released under the [MIT License](LICENSE).
