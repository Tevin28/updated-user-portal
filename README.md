# User Portal Web Application

A Java EE (Servlet + JSP + JDBC + Maven) web application with **user
registration, login, profile management, and an admin dashboard**.

## Features

-   User registration with validation
-   Secure login (with `Remember Me` option)
-   Profile update & password change
-   Role-based access control (`USER` / `ADMIN`)
-   Admin dashboard with:
    -   Search
    -   Update user roles
    -   Delete users (with safeguards)
    -   Notifications for admin actions
-   CSRF protection, authentication filter, and role filter

------------------------------------------------------------------------

## Setup Instructions

### 1. Requirements

-   Java 11+
-   Apache Tomcat 9/10
-   MySQL 8+
-   Maven

### 2. Database Setup

Create a new MySQL database and user:

``` sql
CREATE DATABASE user_portal;
CREATE USER 'portal_user'@'localhost' IDENTIFIED BY 'strong_password';
GRANT ALL PRIVILEGES ON user_portal.* TO 'portal_user'@'localhost';
FLUSH PRIVILEGES;
```

Run the provided schema (`schema.sql`) to create the `users` table.

### 3. Configure Database Connection

Edit `web.xml` or your context parameters with your DB settings:

``` xml
<context-param>
    <param-name>JDBC_URL</param-name>
    <param-value>jdbc:mysql://localhost:3306/user_portal</param-value>
</context-param>

<context-param>
    <param-name>JDBC_USER</param-name>
    <param-value>portal_user</param-value>
</context-param>

<context-param>
    <param-name>JDBC_PASS</param-name>
    <param-value>strong_password</param-value>
</context-param>
```

### 4. Create the First Admin User

``` sql
INSERT INTO users (username, email, password_hash, full_name, role)
VALUES (
    'admin',
    'admin@example.com',
    '$2a$10$replaceThisWithBCryptHash',
    'System Admin',
    'ADMIN'
);
```

Once you have at least one admin, you can log in and manage roles
through the **Admin Dashboard**.

------------------------------------------------------------------------

## Running the App

1.  Build with Maven:

    ``` bash
    mvn clean package
    ```

2.  Start Tomcat and visit:

    -   User login: `http://localhost:8080/your-app/login.jsp`
    -   Registration: `http://localhost:8080/your-app/register.jsp`
    -   Admin dashboard (requires ADMIN login):
        `http://localhost:8080/your-app/admin`

------------------------------------------------------------------------

## Security Notes

-   Registration always creates a **USER** by default.
-   Only admins can promote users to `ADMIN`.
-   CSRF, authentication, and role filters are included for protection.
-   Admins cannot delete or demote themselves.

------------------------------------------------------------------------
## FYI

-   The admin page works and displays all current users however the
-   table doesn't load when you first open the page it needs you to first
-   press the search button then the table populates
