<%@ page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<%
    String activePage = "notifications";
%>

<!DOCTYPE html>
<html>
<head>
    <title>Parent Notifications</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            background-color: #f8f9fa;
        }

        .sidebar {
            width: 250px;
            min-height: 100vh;
            background: #ffffff;
            border-right: 1px solid #dee2e6;
        }

        .sidebar h5 {
            font-weight: 700;
        }

        .sidebar a {
            display: block;
            padding: 10px 15px;
            margin-bottom: 6px;
            border-radius: 8px;
            text-decoration: none;
            color: #333;
            font-weight: 500;
        }

        .sidebar a.active,
        .sidebar a:hover {
            background-color: #0d6efd;
            color: #fff;
        }

        .content {
            flex-grow: 1;
            padding: 24px;
        }

        .card {
            border-radius: 14px;
        }
    </style>
</head>

<body>

<div class="d-flex">

    <!-- ========== SIDEBAR ========== -->
    <div class="sidebar p-3">
        <h5 class="mb-4">PARENT</h5>

        <a href="ParentDashboard"
           class="<%= "dashboard".equals(activePage) ? "active" : "" %>">
           Dashboard
        </a>

        <a href="ParentStudentProfile"
           class="<%= "student".equals(activePage) ? "active" : "" %>">
           Student Details
        </a>

        <a href="ViewParentNotifications"
           class="<%= "notifications".equals(activePage) ? "active" : "" %>">
           Notifications
        </a>

        <a href="ParentFees"
           class="<%= "fees".equals(activePage) ? "active" : "" %>">
           Fees
        </a>

        <hr>
        <a href="Logout" class="text-danger">Logout</a>
    </div>

    <!-- ========== MAIN CONTENT ========== -->
    <div class="content">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3 class="fw-bold">Notifications</h3>
            
        </div>

        <!-- NOTIFICATIONS CARD -->
        <div class="card shadow-sm p-4">

            <c:choose>

                <c:when test="${empty notifications}">
                    <div class="alert alert-info mb-0">
                        No notifications available
                    </div>
                </c:when>

                <c:otherwise>
                    <ul class="list-group list-group-flush">

                        <c:forEach var="n" items="${notifications}">
                            <li class="list-group-item py-3">
                                <strong>${n.title}</strong><br>
                                <span>${n.message}</span>

                                <div class="text-muted small mt-1">
                                    ${n.createdAt}
                                </div>
                            </li>
                        </c:forEach>

                    </ul>
                </c:otherwise>

            </c:choose>

        </div>

    </div>
</div>

</body>
</html>
