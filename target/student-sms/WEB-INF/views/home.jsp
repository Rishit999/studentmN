<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Management System</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/">Student Management System</a>
    <div class="nav-right">
        <a href="${ctx}/admin/login">Admin Login</a>
        <a href="${ctx}/student/login">Student Login</a>
        <a href="${ctx}/student/register">Register</a>
    </div>
</nav>

<div class="container">
    <div class="card hero">
        <c:if test="${param.loggedOut == 'true'}">
            <div class="alert alert-success">You have been logged out successfully.</div>
        </c:if>

        <h1>Welcome to Student Management System</h1>
        <p class="subtitle">
            Role-based web application for managing student records with secure login and session control.
        </p>

        <div class="portal-grid">
            <div class="portal-box">
                <h3>Administrator Portal</h3>
                <p>View, add, update, and delete student records with full database control.</p>
                <a class="btn btn-block" href="${ctx}/admin/login">Admin Login</a>
            </div>
            <div class="portal-box">
                <h3>Student Portal</h3>
                <p>Sign in to view your profile and update your mobile number or address.</p>
                <a class="btn btn-success btn-block" href="${ctx}/student/login">Student Login</a>
            </div>
            <div class="portal-box">
                <h3>New Student?</h3>
                <p>Create your student account with your personal and academic details.</p>
                <a class="btn btn-secondary btn-block" href="${ctx}/student/register">Register Now</a>
            </div>
        </div>

        <div class="tech-strip">
            <span class="badge">JDBC</span>
            <span class="badge">Java Servlets</span>
            <span class="badge">HttpSession &amp; Cookies</span>
            <span class="badge">JSP</span>
            <span class="badge">Spring Core (IoC / DI)</span>
            <span class="badge">Spring MVC</span>
            <span class="badge">MySQL</span>
        </div>
    </div>
</div>
</body>
</html>
