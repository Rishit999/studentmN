<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - Student Management System</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/student/dashboard">SMS Student Portal</a>
    <div class="nav-right">
        <span class="nav-user">
            <span class="badge badge-student">STUDENT</span>
            &nbsp;<c:out value="${sessionScope.fullName}"/>
        </span>
        <form action="${ctx}/logout" method="post" class="inline-form">
            <button type="submit" class="btn btn-logout">Logout</button>
        </form>
    </div>
</nav>

<div class="container">
    <div class="card card-medium">
        <h1>My Profile</h1>
        <p class="subtitle">View your personal and academic details. You can update only your mobile number and address.</p>

        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="detail-grid">
            <div class="detail-label">Student ID</div>
            <div><c:out value="${student.studentId}"/></div>

            <div class="detail-label">Full Name</div>
            <div><c:out value="${student.fullName}"/></div>

            <div class="detail-label">Age</div>
            <div><c:out value="${student.age}"/></div>

            <div class="detail-label">Gender</div>
            <div><c:out value="${student.gender}"/></div>

            <div class="detail-label">Email Address</div>
            <div><c:out value="${student.email}"/></div>

            <div class="detail-label">Course</div>
            <div><c:out value="${student.course}"/></div>

            <div class="detail-label">Username</div>
            <div><c:out value="${student.username}"/></div>
        </div>

        <hr style="border:none; border-top:1px solid #e2e8f0; margin:20px 0;">

        <h2>Update Permitted Information</h2>
        <form action="${ctx}/student/profile/update" method="post">
            <div class="form-group">
                <label for="mobileNumber">Mobile Number (10 digits)</label>
                <input type="text" id="mobileNumber" name="mobileNumber" pattern="[0-9]{10}" maxlength="10"
                       value="<c:out value='${student.mobileNumber}'/>" required>
            </div>
            <div class="form-group">
                <label for="address">Residential Address</label>
                <input type="text" id="address" name="address" minlength="5" maxlength="255"
                       value="<c:out value='${student.address}'/>" required>
            </div>
            <button type="submit" class="btn btn-success">Update Profile</button>
        </form>
    </div>
</div>
</body>
</html>
