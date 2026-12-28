<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Student Management System</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="brand" href="${ctx}/admin/dashboard">SMS Admin Dashboard</a>
    <div class="nav-right">
        <span class="nav-user">
            <span class="badge badge-admin">ADMIN</span>
            &nbsp;<c:out value="${sessionScope.fullName}"/>
        </span>
        <form action="${ctx}/logout" method="post" class="inline-form">
            <button type="submit" class="btn btn-logout">Logout</button>
        </form>
    </div>
</nav>

<div class="container">
    <div class="card">
        <div class="header-row">
            <div>
                <h1>Student Records</h1>
                <p class="subtitle" style="margin-bottom:0;">Manage all registered students (Create, Read, Update, Delete).</p>
            </div>
            <a class="btn btn-success" href="${ctx}/admin/students/new">+ Add Student</a>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="stats">
            <div class="stat-card">
                <div class="stat-num">${students.size()}</div>
                <div class="stat-label">Total Registered Students</div>
            </div>
        </div>

        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Age</th>
                    <th>Gender</th>
                    <th>Email</th>
                    <th>Mobile</th>
                    <th>Course</th>
                    <th>Username</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:choose>
                    <c:when test="${empty students}">
                        <tr>
                            <td colspan="9" class="empty-state">No students registered yet. Click "+ Add Student" to create one.</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${students}">
                            <tr>
                                <td><c:out value="${s.studentId}"/></td>
                                <td><c:out value="${s.fullName}"/></td>
                                <td><c:out value="${s.age}"/></td>
                                <td><c:out value="${s.gender}"/></td>
                                <td><c:out value="${s.email}"/></td>
                                <td><c:out value="${s.mobileNumber}"/></td>
                                <td><c:out value="${s.course}"/></td>
                                <td><c:out value="${s.username}"/></td>
                                <td>
                                    <div class="actions">
                                        <a class="btn btn-sm btn-secondary" href="${ctx}/admin/students/view?id=${s.studentId}">View</a>
                                        <a class="btn btn-sm" href="${ctx}/admin/students/edit?id=${s.studentId}">Edit</a>
                                        <form action="${ctx}/admin/students/delete" method="post" class="inline-form"
                                              onsubmit="return confirm('Delete this student record?');">
                                            <input type="hidden" name="id" value="${s.studentId}">
                                            <button type="submit" class="btn btn-sm btn-danger">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>
