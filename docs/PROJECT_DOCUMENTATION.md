# Student Management System — Project Documentation & Viva Guide

A lightweight, easy-to-explain web application built to practically demonstrate **JDBC**, **Java Servlets**, **HttpSession & Cookies**, **JSP**, **Spring Core (IoC & DI)**, **Spring MVC**, and **MySQL**.

---

## 1. Demo Credentials

| Role | Username | Password | Login URL |
|---|---|---|---|
| **Administrator** | `admin` | `admin123` | `http://localhost:8080/student-sms/admin/login` |
| **Student 1** | `rahul` | `rahul123` | `http://localhost:8080/student-sms/student/login` |
| **Student 2** | `priya` | `priya123` | `http://localhost:8080/student-sms/student/login` |

*(New students can also self-register at `http://localhost:8080/student-sms/student/register`.)*

---

## 2. Where Every Required Technology Is Implemented

Use this table directly during your viva/demonstration:

| Required Technology | Exact Files | How It Works |
|---|---|---|
| **MySQL** | `database/schema.sql` | Defines database `student_mgmt` with `admins` and `students` tables, `AUTO_INCREMENT` ID, `UNIQUE` email/username, `CHECK` on age, `ENUM` gender, and BCrypt-hashed seed accounts. |
| **JDBC** | `dao/DBConnection.java`, `dao/AdminDAO.java`, `dao/StudentDAO.java` | Loads `com.mysql.cj.jdbc.Driver`, reads `db.properties`, opens connections via `DriverManager.getConnection(...)`, and executes CRUD SQL using `PreparedStatement` and `ResultSet` with try-with-resources. |
| **Java Servlet** | `servlet/LoginServlet.java`, `servlet/LogoutServlet.java`, `servlet/AuthFilter.java` | Single `@WebServlet` handles both `/auth/admin-login` and `/auth/student-login`; `LogoutServlet` accepts POST only (blocks cross-site GET logout); `@WebFilter("/*")` normalizes via `getServletPath()` to prevent URL bypasses and enforce RBAC. |
| **HttpSession & Cookies** | `LoginServlet.java`, `LogoutServlet.java`, `AuthFilter.java` | Creates a fresh `HttpSession` on login (`role`, `userId`, `username`, `fullName`; 30-min timeout in `web.xml`), invalidates it on logout, and sets `HttpOnly` cookie (`sms_last_admin` / `sms_last_student`) displayed on the login page as a "Welcome back" hint. |
| **Spring Core (IoC & DI)** | `config/AppConfig.java`, `web.xml` (`ContextLoaderListener`) | Java-based IoC container registers `DBConnection` and `BCryptPasswordEncoder` as `@Bean`s and scans `com.sms.dao`. Constructor injection supplies `DBConnection` into `AdminDAO` and `StudentDAO`, and `StudentDAO` / `PasswordEncoder` into Controllers. Servlets pull beans via `WebApplicationContextUtils`. |
| **Spring MVC** | `config/WebConfig.java`, `controller/HomeController.java`, `controller/AdminController.java`, `controller/StudentController.java` | `DispatcherServlet` routes requests to `@Controller` methods using `@GetMapping`, `@PostMapping`, `@ModelAttribute`, `@RequestParam`, `Model`, and `RedirectAttributes`. `InternalResourceViewResolver` maps logical view names to `/WEB-INF/views/*.jsp`. |
| **JSP + JSTL** | `src/main/webapp/WEB-INF/views/*.jsp` | Dynamic pages using JSTL `<c:out>`, `<c:if>`, `<c:forEach>`, and `<c:choose>` for XSS-safe rendering of student lists, forms, profile views, and flash messages. |

---

## 3. Architecture & Request Flow

```text
Browser
  │
  ├── POST /auth/admin-login   ──► LoginServlet        ──► AdminDAO (JDBC)   ──► MySQL
  ├── POST /auth/student-login ──► LoginServlet        ──► StudentDAO (JDBC) ──► MySQL
  ├── POST /logout             ──► LogoutServlet       ──► invalidates HttpSession (POST only)
  │
  └── GET/POST /admin/* or /student/*
         │
         ▼
      AuthFilter (@WebFilter)
         │  (checks HttpSession role; allows /admin/login, /student/login, /student/register;
         │   sets Cache-Control: no-store so Back button cannot show logged-out pages)
         ▼
      DispatcherServlet (Spring MVC Front Controller)
         │
         ▼
      HomeController / AdminController / StudentController
         │  (uses StudentDAO + PasswordEncoder injected by Spring IoC)
         ▼
      InternalResourceViewResolver ──► /WEB-INF/views/*.jsp
```

---

## 4. Security Features

1. **BCrypt password hashing** — `BCryptPasswordEncoder` stores salted hashes; plain-text passwords are never saved in MySQL.
2. **SQL Injection prevention** — Every query uses parameterized `PreparedStatement` (`?` placeholders).
3. **XSS protection** — JSP views render user-supplied values via `<c:out value="..."/>`.
4. **Session fixation protection** — Login servlets invalidate any existing session before creating a new one.
5. **Role-Based Access Control (RBAC)** — `AuthFilter` prevents students from opening any `/admin/*` URL and redirects unauthenticated users to login.
6. **Student profile restriction** — `StudentController.updateProfile()` reads `studentId` strictly from `HttpSession` (never from a form field), and `StudentDAO.updateProfileByStudent()` executes `UPDATE students SET mobile_number = ?, address = ? WHERE student_id = ?`.
7. **POST-only delete** — Deleting a student uses HTTP `POST` instead of `GET`.
8. **No-cache headers** — Prevents the browser Back button from displaying protected dashboards after logout.
9. **Input validation** — Both HTML5 form constraints and server-side checks in `util/ValidationUtil.java`.

---

## 5. Project Structure (Only 14 Small Java Files!)

```text
e:\ajp\
├── pom.xml                                  # Maven dependencies & WAR packaging
├── database/
│   └── schema.sql                           # MySQL schema + sample seed data
├── docs/
│   └── PROJECT_DOCUMENTATION.md             # This documentation & viva guide
└── src/main/
    ├── java/com/sms/
    │   ├── config/
    │   │   ├── AppConfig.java               # Spring Core IoC container (@Bean definitions)
    │   │   └── WebConfig.java               # Spring MVC ViewResolver & static CSS handler
    │   ├── model/
    │   │   ├── Admin.java                   # Admin JavaBean
    │   │   └── Student.java                 # Student JavaBean
    │   ├── dao/
    │   │   ├── DBConnection.java            # JDBC DriverManager helper
    │   │   ├── AdminDAO.java                # JDBC admin lookup
    │   │   └── StudentDAO.java              # JDBC CRUD for students
    │   ├── servlet/
    │   │   ├── AuthFilter.java              # Session & RBAC Servlet Filter (getServletPath)
    │   │   ├── LoginServlet.java            # Shared Admin & Student login Servlet
    │   │   └── LogoutServlet.java           # POST-only Logout Servlet
    │   ├── controller/
    │   │   ├── HomeController.java          # Home & login view routes
    │   │   ├── AdminController.java         # Admin CRUD routes
    │   │   └── StudentController.java       # Student register, view & profile update routes
    │   └── util/
    │       └── ValidationUtil.java          # Input validation helper
    ├── resources/
    │   └── db.properties                    # MySQL URL, username, password
    └── webapp/
        ├── css/style.css                    # Clean responsive UI styles
        └── WEB-INF/
            ├── web.xml                      # ContextLoaderListener + DispatcherServlet
            └── views/
                ├── home.jsp
                ├── admin-login.jsp
                ├── student-login.jsp
                ├── student-register.jsp
                ├── admin-dashboard.jsp
                ├── admin-student-form.jsp   # Reused for Add & Edit
                ├── admin-student-view.jsp
                └── student-dashboard.jsp
```

---

## 6. How to Run (Windows Setup in This Workspace)

1. **Start MySQL 8.4** (if not already running):
   ```powershell
   & "C:\mysql-8.4.9\PFiles64\MySQL\MySQL Server 8.4\bin\mysqld.exe" --datadir="C:\mysql-8.4.9\data" --console
   ```
2. **Import database schema**:
   ```powershell
   Get-Content e:\ajp\database\schema.sql -Raw | & "C:\mysql-8.4.9\PFiles64\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root
   ```
   *(If your MySQL root user has a password, add `-p` and update `db.password` in `src/main/resources/db.properties` before building.)*
3. **Build the WAR**:
   ```powershell
   Set-Location e:\ajp
   mvn clean package -DskipTests
   ```
4. **Deploy to Tomcat 11**:
   ```powershell
   Copy-Item e:\ajp\target\student-sms.war C:\apache-tomcat-11.0.30\webapps\student-sms.war -Force
   C:\apache-tomcat-11.0.30\bin\startup.bat
   ```
5. **Open in browser**: `http://localhost:8080/student-sms/`

---

## 7. Quick Viva Questions & Short Answers

1. **Why do you have both `ContextLoaderListener` and `DispatcherServlet` in `web.xml`?**
   - `ContextLoaderListener` starts the **root Spring Core IoC container** (`AppConfig`) holding shared beans (`DBConnection`, `PasswordEncoder`, DAOs). `DispatcherServlet` starts the **Spring MVC web container** (`WebConfig`) holding Controllers and the ViewResolver. This lets both Servlets (`LoginServlet`) and Spring MVC Controllers share the exact same bean instances.
2. **How do your Java Servlets access Spring Beans?**
   - Inside `init()`, they call `WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext()).getBean(...)`.
3. **Why did you use `PreparedStatement` instead of `Statement`?**
   - `PreparedStatement` precompiles SQL and binds parameters safely with `?`, completely preventing SQL injection attacks.
4. **What is Dependency Injection in your project?**
   - Instead of calling `new DBConnection()` inside `StudentDAO` or `new StudentDAO()` inside `AdminController`, Spring creates those objects once and passes them through the constructor (**constructor injection**).
5. **How do you stop a student from changing their Student ID or opening another student's profile?**
   - `AuthFilter` blocks `/admin/*` unless `session.getAttribute("role")` equals `"ADMIN"`.
   - `StudentController.dashboard()` and `updateProfile()` read `studentId` only from `HttpSession`, never from URL parameters or hidden form inputs.
   - `StudentDAO.updateProfileByStudent()` only updates `mobile_number` and `address` in SQL.
6. **What is the difference between `HttpSession` and `Cookie` in your project?**
   - `HttpSession` stores trusted login state (`role`, `userId`, `username`, `fullName`) **on the server**; the browser only holds the `JSESSIONID` token.
   - Custom `HttpOnly` cookies (`sms_last_admin`, `sms_last_student`) are stored **in the browser** and read on the login pages to display a "Welcome back" hint. Authorization always checks the server-side `HttpSession`, never cookies.
7. **Why are JSPs placed inside `WEB-INF/views/`?**
   - Files inside `WEB-INF/` cannot be opened directly from the browser URL bar; users must go through Spring MVC Controllers and `AuthFilter`.
8. **How are passwords secured?**
   - With `BCryptPasswordEncoder` (one-way salted hash). On login, `passwordEncoder.matches(rawPassword, storedHash)` verifies the password without ever decrypting it.
9. **What happens if someone presses the browser Back button after logging out?**
   - `LogoutServlet` calls `session.invalidate()` (POST only). `AuthFilter` sends `Cache-Control: no-cache, no-store, must-revalidate` headers, so the browser requests the server again and gets redirected to login.
10. **Why is `InternalResourceViewResolver` used?**
    - Controllers return short logical names like `"admin-dashboard"`; `InternalResourceViewResolver` adds prefix `/WEB-INF/views/` and suffix `.jsp` to locate the real JSP page.
