<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Registration - Student Management System</title>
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
    <div class="card card-medium">
        <h1>Student Registration</h1>
        <p class="subtitle">Fill in your details to create your student account.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form action="${ctx}/student/register" method="post">
            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" minlength="2" maxlength="100"
                           value="<c:out value='${student.fullName}'/>" required>
                </div>
                <div class="form-group">
                    <label for="age">Age</label>
                    <input type="number" id="age" name="age" min="10" max="100"
                           value="${student.age > 0 ? student.age : ''}" required>
                </div>
                <div class="form-group">
                    <label for="gender">Gender</label>
                    <select id="gender" name="gender" required>
                        <option value="">-- Select Gender --</option>
                        <option value="Male" ${student.gender == 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${student.gender == 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Other" ${student.gender == 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" maxlength="120"
                           value="<c:out value='${student.email}'/>" required>
                </div>
                <div class="form-group">
                    <label for="mobileNumber">Mobile Number (10 digits)</label>
                    <input type="text" id="mobileNumber" name="mobileNumber" pattern="[0-9]{10}" maxlength="10"
                           value="<c:out value='${student.mobileNumber}'/>" required>
                </div>
                <div class="form-group">
                    <label for="course">Course</label>
                    <input type="text" id="course" name="course" maxlength="100" placeholder="e.g. B.Tech Computer Science"
                           value="<c:out value='${student.course}'/>" required>
                </div>
                <div class="form-group full">
                    <label for="address">Residential Address</label>
                    <input type="text" id="address" name="address" minlength="5" maxlength="255"
                           value="<c:out value='${student.address}'/>" required>
                </div>
                <div class="form-group">
                    <label for="username">Username (4-20 chars)</label>
                    <input type="text" id="username" name="username" pattern="[A-Za-z0-9_]{4,20}" maxlength="20"
                           value="<c:out value='${student.username}'/>" required>
                </div>
                <div class="form-group">
                    <label for="password">Password (6-72 chars)</label>
                    <input type="password" id="password" name="password" minlength="6" maxlength="72" required>
                </div>
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-success">Register</button>
                <a class="btn btn-secondary" href="${ctx}/student/login">Cancel</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>
