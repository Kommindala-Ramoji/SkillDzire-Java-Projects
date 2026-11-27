# Employee Management System (EMS)

A production-structured RESTful backend application built with **Spring Boot 3.2.5**, **Spring Data JPA**, **MySQL**, **JWT Authentication**, and **OpenAPI/Swagger UI** for managing employees, departments, and monthly payroll records with role-based access control (`ADMIN`, `HR`, `EMPLOYEE`).

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language & Runtime | Java 17+ |
| Framework | Spring Boot 3.2.5 (`Web`, `Data JPA`, `Security`, `Validation`) |
| Database | MySQL 8+ (`mysql-connector-j`) |
| Authentication | Stateless JWT (`io.jsonwebtoken:jjwt-*` 0.12.5) + BCrypt |
| API Documentation | Springdoc OpenAPI / Swagger UI 2.5.0 |
| Boilerplate Reduction | Lombok |
| Build & Testing | Maven, JUnit 5, Mockito |

---

## Project Structure

```text
EmployeeManagementSystem/
├── .gitignore
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/skilldezire/ems/
    │   │   ├── EmsApplication.java
    │   │   ├── config/
    │   │   │   ├── JwtAuthFilter.java
    │   │   │   ├── JwtUtil.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── EmployeeController.java
    │   │   │   └── PayrollController.java
    │   │   ├── dto/
    │   │   │   ├── AuthResponse.java
    │   │   │   ├── LoginRequest.java
    │   │   │   └── RegisterRequest.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── model/
    │   │   │   ├── Department.java
    │   │   │   ├── Employee.java
    │   │   │   ├── Payroll.java
    │   │   │   ├── Role.java
    │   │   │   └── User.java
    │   │   ├── repository/
    │   │   │   ├── DepartmentRepository.java
    │   │   │   ├── EmployeeRepository.java
    │   │   │   ├── PayrollRepository.java
    │   │   │   └── UserRepository.java
    │   │   └── service/
    │   │       ├── EmployeeService.java
    │   │       ├── PayrollService.java
    │   │       └── UserService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/skilldezire/ems/service/
            └── EmployeeServiceTest.java
```

---

## Database Schema

Hibernate automatically manages schema updates (`spring.jpa.hibernate.ddl-auto=update`) in the `ems_db` MySQL database:

### `users`
| Column | Type | Constraints |
| --- | --- | --- |
| `id` | `BIGINT` | Primary Key, Auto-increment |
| `username` | `VARCHAR(60)` | Not Null, Unique |
| `email` | `VARCHAR(120)` | Not Null, Unique |
| `password` | `VARCHAR(255)` | Not Null (BCrypt hash) |
| `role` | `VARCHAR(20)` | Not Null (`ADMIN`, `HR`, `EMPLOYEE`) |
| `enabled` | `BOOLEAN` | Not Null, Default `true` |
| `created_at` | `DATETIME` | Not Null |

### `departments`
| Column | Type | Constraints |
| --- | --- | --- |
| `id` | `BIGINT` | Primary Key, Auto-increment |
| `name` | `VARCHAR(100)` | Not Null, Unique |
| `code` | `VARCHAR(20)` | Not Null, Unique |
| `description` | `VARCHAR(255)` | Nullable |
| `created_at` | `DATETIME` | Not Null |
| `updated_at` | `DATETIME` | Nullable |

### `employees`
| Column | Type | Constraints |
| --- | --- | --- |
| `id` | `BIGINT` | Primary Key, Auto-increment |
| `employee_code` | `VARCHAR(30)` | Not Null, Unique |
| `first_name` | `VARCHAR(80)` | Not Null |
| `last_name` | `VARCHAR(80)` | Not Null |
| `email` | `VARCHAR(120)` | Not Null, Unique |
| `phone` | `VARCHAR(20)` | Nullable |
| `designation` | `VARCHAR(100)` | Not Null |
| `base_salary` | `DECIMAL(12,2)` | Not Null |
| `hire_date` | `DATE` | Not Null |
| `active` | `BOOLEAN` | Not Null, Default `true` |
| `department_id` | `BIGINT` | Foreign Key -> `departments(id)` |
| `created_at` | `DATETIME` | Not Null |
| `updated_at` | `DATETIME` | Nullable |

### `payrolls`
| Column | Type | Constraints |
| --- | --- | --- |
| `id` | `BIGINT` | Primary Key, Auto-increment |
| `employee_id` | `BIGINT` | Not Null, Foreign Key -> `employees(id)` |
| `pay_month` | `INT` | Not Null (`1`-`12`) |
| `pay_year` | `INT` | Not Null (`>= 2000`) |
| `basic_pay` | `DECIMAL(12,2)` | Not Null |
| `allowances` | `DECIMAL(12,2)` | Not Null, Default `0.00` |
| `deductions` | `DECIMAL(12,2)` | Not Null, Default `0.00` |
| `net_pay` | `DECIMAL(12,2)` | Not Null (`basic_pay + allowances - deductions`) |
| `payment_date` | `DATE` | Nullable |
| `status` | `VARCHAR(30)` | Not Null (e.g., `PROCESSED`, `PAID`) |
| `created_at` | `DATETIME` | Not Null |

---

## API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a new user and receive a JWT |
| `POST` | `/api/auth/login` | Public | Authenticate credentials and receive a JWT |

### Employees (`/api/employees`)
| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/employees` | `ADMIN`, `HR` | Create a new employee (optional `?departmentId=`) |
| `GET` | `/api/employees` | Authenticated | List all employees |
| `GET` | `/api/employees/active` | Authenticated | List active employees |
| `GET` | `/api/employees/{id}` | Authenticated | Get employee by ID |
| `GET` | `/api/employees/department/{departmentId}` | Authenticated | List employees in a department |
| `PUT` | `/api/employees/{id}` | `ADMIN`, `HR` | Update employee details (optional `?departmentId=`) |
| `PATCH` | `/api/employees/{id}/deactivate` | `ADMIN`, `HR` | Soft-deactivate an employee |
| `DELETE` | `/api/employees/{id}` | `ADMIN` | Permanently delete an employee |

### Payroll (`/api/payrolls`)
| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/payrolls/employee/{employeeId}` | `ADMIN`, `HR` | Generate monthly payroll for an employee |
| `GET` | `/api/payrolls` | `ADMIN`, `HR` | List all payroll records |
| `GET` | `/api/payrolls/{id}` | Authenticated | Get payroll record by ID |
| `GET` | `/api/payrolls/employee/{employeeId}` | Authenticated | List payroll history for an employee |
| `GET` | `/api/payrolls/period?year=2026&month=11` | `ADMIN`, `HR` | List payroll records for a specific year and month |
| `PATCH` | `/api/payrolls/{id}/status?status=PAID` | `ADMIN`, `HR` | Update payroll status |
| `DELETE` | `/api/payrolls/{id}` | `ADMIN` | Delete a payroll record |

---

## Setup & Running Locally

### Prerequisites
- JDK 17 or higher
- Maven 3.8+
- MySQL 8+ running on `localhost:3306`

### 1. Configure Environment & Database
Update `src/main/resources/application.properties` (or override via environment variables) with your MySQL credentials and JWT secret:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

Optional environment variables:
- `EMS_JWT_SECRET`: Base64-encoded 256-bit (32+ byte) secret key
- `EMS_JWT_EXPIRATION_MS`: Token validity duration in milliseconds (default `86400000`)

### 2. Build & Run Tests
```bash
mvn test
```

### 3. Start the Application
```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

### 4. Explore API Docs
Open Swagger UI in your browser:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
