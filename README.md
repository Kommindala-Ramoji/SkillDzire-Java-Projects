# 🚀 SkillDezire Java Projects Portfolio

A production-grade, original collection of 5 Java projects covering core OOP, desktop GUI development, web applications, enterprise Spring Boot REST APIs, and database connectivity.

---

## 📂 Project Catalog

| # | Project Name | Type | Tech Stack | Architecture / Highlights |
|---|--------------|------|------------|---------------------------|
| 1 | [ExpenseTracker](./ExpenseTracker) | Desktop GUI | Java Swing, AWT, Flat Look & Feel, CSV Persistence | Multi-card dashboard, real-time balance computation, category analytics, transaction history |
| 2 | [VirtualPetSimulator](./VirtualPetSimulator) | Desktop GUI Game | Java Swing, OOP (Polymorphism, Inheritance), `javax.swing.Timer` | Interactive pet simulation with auto-decay timers, custom rendering, multi-species behavior |
| 3 | [EmployeeManagementSystem](./EmployeeManagementSystem) | Enterprise Web API | Spring Boot 3.2.5, Spring Security, JWT, JPA / Hibernate, MySQL, OpenAPI / Swagger | Enterprise RESTful service, role-based access control (RBAC), DTO mapping, pagination & sorting |
| 4 | [StudentFeedbackSystem](./StudentFeedbackSystem) | Web Application | Java Servlets, JSP, JDBC, Apache Tomcat, MySQL, HTML5 / CSS3 | Dynamic feedback collection, ratings aggregation, administrator portal, session auth |
| 5 | [StudentManagementSystem](./StudentManagementSystem) | Console / CLI | Core Java, JDBC, DAO Pattern, MySQL, ANSI Box UI | Clean CLI box-drawing tables, full CRUD, PreparedStatement security, connection pooling |

---

## 🛠️ Prerequisites & Setup

- **Java Development Kit**: JDK 17+ (Tested on JDK 21 & JDK 27)
- **Build Tool**: Apache Maven 3.8+ (for Spring Boot & Servlet projects)
- **Database**: MySQL 8.0+ (for Employee, Feedback, and Student Management systems)

---

## 🚀 Running Each Project

### 1. Expense Tracker (Desktop Swing)
```bash
cd ExpenseTracker
javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
java -cp out com.skilldezire.expensetracker.ExpenseTracker
```

### 2. Virtual Pet Simulator (Desktop Swing)
```bash
cd VirtualPetSimulator
javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
java -cp out com.skilldezire.virtualpet.VirtualPetSimulator
```

### 3. Employee Management System (Spring Boot 3)
```bash
cd EmployeeManagementSystem
mvn clean spring-boot:run
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### 4. Student Feedback System (JSP / Servlet WAR)
```bash
cd StudentFeedbackSystem
mvn clean package
# Deploy target/StudentFeedbackSystem.war to Tomcat /webapps
```

### 5. Student Management System (Console JDBC)
```bash
cd StudentManagementSystem
# Ensure MySQL is running and schema.sql is executed
javac -d out (Get-ChildItem -Recurse -Filter *.java src/main/java).FullName
java -cp "out;lib/*" com.skilldezire.studentmgmt.StudentManagementSystem
```

---

## 📜 License
This repository is released under the [MIT License](LICENSE).
