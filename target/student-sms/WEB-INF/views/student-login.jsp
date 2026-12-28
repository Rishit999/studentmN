<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Login - Student Management System</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/">Student Management System</a>
    <div class="nav-right">
        <a href="${ctx}/">Home</a>
        <a href="${ctx}/student/register">Register</a>
        <a href="${ctx}/admin/login">Admin Login</a>
    </div>
</nav>

<div class="container">
    <div class="card card-narrow">
        <span class="badge badge-student">Student</span>
        <h1 style="margin-top:8px;">Student Login</h1>
        <p class="subtitle">Access your personal and academic profile.</p>

        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${param.error == 'empty'}">
            <div class="alert alert-error">Please enter both username and password.</div>
        </c:if>
        <c:if test="${param.error == 'invalid'}">
            <div class="alert alert-error">Invalid student username or password.</div>
        </c:if>
        <c:if test="${param.error == 'unauthorized'}">
            <div class="alert alert-error">Access denied. Please log in as a Student.</div>
        </c:if>
        <c:if test="${param.error == 'deleted'}">
            <div class="alert alert-error">Your account is no longer active. Please contact the administrator.</div>
        </c:if>

        <c:if test="${not empty cookie.sms_last_student.value}">
            <div class="alert alert-info">
                Welcome back! Last student user (from Cookie): <strong><c:out value="${cookie.sms_last_student.value}"/></strong>
            </div>
        </c:if>

        <%-- Form posts directly to LoginServlet (@WebServlet("/auth/student-login")) --%>
        <form action="${ctx}/auth/student-login" method="post">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" maxlength="20"
                       value="<c:out value='${cookie.sms_last_student.value}'/>" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" maxlength="72" required>
            </div>
            <button type="submit" class="btn btn-success btn-block">Login as Student</button>
        </form>

        <p class="hint">New student? <a href="${ctx}/student/register">Create an account</a></p>
        <p class="hint">Sample login: <code>rahul</code> / <code>rahul123</code></p>
    </div>
</div>
</body>
</html>
