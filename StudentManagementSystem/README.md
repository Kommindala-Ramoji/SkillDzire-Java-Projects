# Student Management System (Java + JDBC)

A clean, layered console application for managing student records in MySQL using pure Java JDBC (`java.sql.*`), `PreparedStatement` queries, input validation, and an ANSI-styled terminal interface.

---

## Features

- **Full CRUD Operations**: Register new students, view all records, look up a student by ID, update existing student details, and delete records with confirmation.
- **Name Search**: Case-insensitive partial name search powered by parameterized `LIKE` queries.
- **Layered Architecture**: Clean separation across `model`, `db`, `dao`, `service`, `util`, and `ui` packages.
- **Safe JDBC Practices**: Uses `PreparedStatement` and `try-with-resources` across all database operations to prevent SQL injection and resource leaks.
- **Input Validation**: Validates student names, ages, letter/numeric grades, email addresses, and phone numbers before hitting the database.
- **Rich Console Interface**: Features an ASCII art banner, ANSI color-coded prompts and status alerts, and dynamically sized Unicode/ASCII box-drawing tables.
- **Flexible Configuration**: Reads connection settings from `db.properties` (classpath or `src/main/resources/db.properties`) with built-in fallback defaults.

---

## Tech Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 11+) |
| **Database Access** | JDBC (`java.sql.*`) |
| **Database** | MySQL 8.0+ |
| **JDBC Driver** | `mysql-connector-j` 8.0.33 |
| **Build Options** | Apache Maven or `javac` / `java` |

---

## Project Structure

```text
StudentManagementSystem/
├── .gitignore
├── pom.xml
├── README.md
├── sql/
│   └── schema.sql
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── skilldezire/
        │           └── studentmgmt/
        │               ├── StudentManagementSystem.java
        │               ├── dao/
        │               │   ├── StudentDAO.java
        │               │   └── StudentDAOImpl.java
        │               ├── db/
        │               │   └── DBConnection.java
        │               ├── model/
        │               │   └── Student.java
        │               ├── service/
        │               │   └── StudentService.java
        │               ├── ui/
        │               │   └── ConsoleUI.java
        │               └── util/
        │                   ├── InputValidator.java
        │                   └── TableFormatter.java
        └── resources/
            └── db.properties
```

---

## Database Setup

1. Ensure MySQL Server (8.0+) is installed and running.
2. Create the `school` database and `students` table using the provided SQL script:

   ```bash
   mysql -u root -p < sql/schema.sql
   ```

3. Configure your MySQL credentials in `src/main/resources/db.properties`:

   ```properties
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/school?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.username=root
   db.password=your_mysql_password
   ```

---

## How to Build and Run

### Option 1: Using Apache Maven

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.skilldezire.studentmgmt.StudentManagementSystem"
```

Or package a JAR and run with the MySQL connector on the classpath:

```bash
mvn clean package
```

### Option 2: Using `javac` and `java` Directly

1. Compile all Java sources into `out/`:

   **Windows (PowerShell):**
   ```powershell
   New-Item -ItemType Directory -Force -Path out | Out-Null
   javac -d out (Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName })
   ```

   **Linux / macOS:**
   ```bash
   mkdir -p out
   javac -d out $(find src/main/java -name "*.java")
   ```

2. Run with `mysql-connector-j-8.0.33.jar` on the classpath:

   **Windows:**
   ```powershell
   java -cp "out;src\main\resources;path\to\mysql-connector-j-8.0.33.jar" com.skilldezire.studentmgmt.StudentManagementSystem
   ```

   **Linux / macOS:**
   ```bash
   java -cp "out:src/main/resources:path/to/mysql-connector-j-8.0.33.jar" com.skilldezire.studentmgmt.StudentManagementSystem
   ```

---

## Valid Input Rules

- **Name**: 2 to 100 characters; letters, spaces, dots, hyphens, and apostrophes allowed.
- **Age**: Integer between `5` and `100`.
- **Grade**: Standard grades (`A+`, `A`, `A-`, `B+`, `B`, `B-`, `C+`, `C`, `C-`, `D+`, `D`, `F`, `O`, `S`) or percentage/GPA (`0`–`100`).
- **Email**: Valid email format (must be unique per student).
- **Phone**: 10 to 15 digits (optional leading `+`, spaces, or hyphens).
