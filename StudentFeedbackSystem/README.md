# Student Feedback System

A Java Web application built with **Servlets, JSP, JSTL, JDBC, and MySQL** for collecting structured student feedback and reviewing submissions in a protected admin dashboard.

---

## Features

- **Responsive Feedback Form** (`index.html`): Clean card layout with category selection, interactive 5-star rating picker, character counter, and client-side validation.
- **Server-Side Validation & XSS Protection** (`ValidationUtil`): Enforces required fields, valid email syntax, rating bounds (1–5), length limits, and HTML entity escaping.
- **SQL Injection Prevention** (`FeedbackDAO`): Every database read and write uses `PreparedStatement` with bound parameters.
- **Animated Confirmation Page** (`success.jsp`): Displays an animated checkmark and submission summary after saving feedback.
- **Protected Admin Dashboard** (`admin.jsp` + `AuthFilter`): Session-based authentication with cache-control headers, summary metrics (total entries, average rating, 5-star count), and live search/filtering by keyword, category, and star rating.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Backend | Java 8+, Servlet API 4.0.1, JSP 2.3.3, JSTL 1.2 |
| Database | MySQL 8.x, `mysql-connector-j` 8.0.33 (JDBC) |
| Frontend | HTML5, CSS3 (Responsive Flexbox/Grid), Vanilla JavaScript |
| Build Tool | Apache Maven (WAR packaging) |
| App Server | Apache Tomcat 9.x |

---

## Project Structure

```text
StudentFeedbackSystem/
├── pom.xml
├── .gitignore
├── README.md
├── sql/
│   └── schema.sql
└── src/
    └── main/
        ├── java/com/skilldezire/feedback/
        │   ├── dao/FeedbackDAO.java
        │   ├── db/DBConnection.java
        │   ├── filter/AuthFilter.java
        │   ├── model/Feedback.java
        │   ├── servlet/
        │   │   ├── FeedbackServlet.java
        │   │   ├── LoginServlet.java
        │   │   ├── LogoutServlet.java
        │   │   └── ViewFeedbackServlet.java
        │   └── util/ValidationUtil.java
        └── webapp/
            ├── WEB-INF/web.xml
            ├── css/style.css
            ├── index.html
            ├── login.html
            ├── success.jsp
            └── admin.jsp
```

---

## Database Setup

1. Ensure **MySQL Server** is running locally (default port `3306`).
2. Run the schema script to create the `feedback_db` database and `feedback` table:

   ```bash
   mysql -u root -p < sql/schema.sql
   ```

3. Configure database credentials using environment variables (recommended) before starting Tomcat:

   | Variable | Default Value |
   | :--- | :--- |
   | `FEEDBACK_DB_URL` | `jdbc:mysql://localhost:3306/feedback_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
   | `FEEDBACK_DB_USER` | `root` |
   | `FEEDBACK_DB_PASSWORD` | `root` |

---

## Admin Credentials

For local evaluation, the default admin credentials fall back to:

- **Username:** `admin`
- **Password:** `admin123`

In production or shared environments, override these defaults via environment variables:

- `FEEDBACK_ADMIN_USER`
- `FEEDBACK_ADMIN_PASSWORD`

---

## Build & Tomcat Deployment

1. **Build the WAR package** using Maven:

   ```bash
   mvn clean package
   ```

   This produces `target/StudentFeedbackSystem.war`.

2. **Deploy to Apache Tomcat 9:**
   - Copy `target/StudentFeedbackSystem.war` into `<TOMCAT_HOME>/webapps/`.
   - Start Tomcat (`<TOMCAT_HOME>/bin/startup.bat` on Windows or `startup.sh` on Linux/macOS).

3. **Open in browser:**
   - Feedback Form: `http://localhost:8080/StudentFeedbackSystem/`
   - Admin Login: `http://localhost:8080/StudentFeedbackSystem/login.html`

---

## License

This project is released for educational and portfolio use.
