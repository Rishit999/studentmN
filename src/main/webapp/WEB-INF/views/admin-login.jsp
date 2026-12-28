<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Login - Student Management System</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/">Student Management System</a>
    <div class="nav-right">
        <a href="${ctx}/">Home</a>
        <a href="${ctx}/student/login">Student Login</a>
    </div>
</nav>

<div class="container">
    <div class="card card-narrow">
        <span class="badge badge-admin">Administrator</span>
        <h1 style="margin-top:8px;">Admin Login</h1>
        <p class="subtitle">Sign in to manage student records.</p>

        <c:if test="${param.error == 'empty'}">
            <div class="alert alert-error">Please enter both username and password.</div>
        </c:if>
        <c:if test="${param.error == 'invalid'}">
            <div class="alert alert-error">Invalid administrator username or password.</div>
        </c:if>
        <c:if test="${param.error == 'unauthorized'}">
            <div class="alert alert-error">Access denied. Please log in as an Administrator.</div>
        </c:if>

        <c:if test="${not empty cookie.sms_last_admin.value}">
            <div class="alert alert-info">
                Welcome back! Last admin user (from Cookie): <strong><c:out value="${cookie.sms_last_admin.value}"/></strong>
            </div>
        </c:if>

        <%-- Form posts directly to LoginServlet (@WebServlet("/auth/admin-login")) --%>
        <form action="${ctx}/auth/admin-login" method="post">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" maxlength="50"
                       value="<c:out value='${cookie.sms_last_admin.value}'/>" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" maxlength="72" required>
            </div>
            <button type="submit" class="btn btn-block">Login as Admin</button>
        </form>

        <p class="hint">Demo login: <code>admin</code> / <code>admin123</code></p>
    </div>
</div>
</body>
</html>
