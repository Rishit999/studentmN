<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Details - SMS Admin</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/admin/dashboard">SMS Admin Dashboard</a>
    <div class="nav-right">
        <a href="${ctx}/admin/dashboard">All Students</a>
        <form action="${ctx}/logout" method="post" class="inline-form">
            <button type="submit" class="btn btn-logout">Logout</button>
        </form>
    </div>
</nav>

<div class="container">
    <div class="card card-medium">
        <h1>Student Details</h1>
        <p class="subtitle">Complete record for student ID #<c:out value="${student.studentId}"/>.</p>

        <div class="detail-grid">
            <div class="detail-label">Student ID</div>
            <div><c:out value="${student.studentId}"/></div>

            <div class="detail-label">Full Name</div>
            <div><c:out value="${student.fullName}"/></div>

            <div class="detail-label">Age</div>
            <div><c:out value="${student.age}"/></div>

            <div class="detail-label">Gender</div>
            <div><c:out value="${student.gender}"/></div>

            <div class="detail-label">Email</div>
            <div><c:out value="${student.email}"/></div>

            <div class="detail-label">Mobile Number</div>
            <div><c:out value="${student.mobileNumber}"/></div>

            <div class="detail-label">Course</div>
            <div><c:out value="${student.course}"/></div>

            <div class="detail-label">Address</div>
            <div><c:out value="${student.address}"/></div>

            <div class="detail-label">Username</div>
            <div><c:out value="${student.username}"/></div>
        </div>

        <div class="form-actions">
            <a class="btn" href="${ctx}/admin/students/edit?id=${student.studentId}">Edit Student</a>
            <form action="${ctx}/admin/students/delete" method="post" class="inline-form"
                  onsubmit="return confirm('Delete this student record?');">
                <input type="hidden" name="id" value="${student.studentId}">
                <button type="submit" class="btn btn-danger">Delete Student</button>
            </form>
            <a class="btn btn-secondary" href="${ctx}/admin/dashboard">Back to List</a>
        </div>
    </div>
</div>
</body>
</html>
