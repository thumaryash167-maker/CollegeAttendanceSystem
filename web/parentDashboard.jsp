<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.Map" %>

<%
    Map<Integer, Integer> monthlyAttendance =
        (Map<Integer, Integer>) request.getAttribute("monthlyAttendance");

    String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};

    StringBuilder labels = new StringBuilder();
    StringBuilder values = new StringBuilder();

    if (monthlyAttendance != null) {
        for (Map.Entry<Integer, Integer> e : monthlyAttendance.entrySet()) {
            labels.append("'").append(months[e.getKey() - 1]).append("',");
            values.append(e.getValue()).append(",");
        }
    }
%>
<%
    Map<String, Integer> subjectWiseAttendance =
        (Map<String, Integer>) request.getAttribute("subjectWiseAttendance");

    StringBuilder subjectLabels = new StringBuilder();
    StringBuilder subjectValues = new StringBuilder();

    if (subjectWiseAttendance != null) {
        for (Map.Entry<String, Integer> e : subjectWiseAttendance.entrySet()) {
            subjectLabels.append("'").append(e.getKey()).append("',");
            subjectValues.append(e.getValue()).append(",");
        }
    }
%>


<!DOCTYPE html>
<html>
<head>
    <title>Parent Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

    <style>
        body { background-color: #f8f9fa; }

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

    <a href="ParentDashboard" class="active">Dashboard</a>

    <a href="ParentStudentProfile">Student Details</a>

    <a href="ViewParentNotifications">Notifications</a>

    <a href="ParentFees">Fees</a>

    <hr>
    <a href="Logout" class="text-danger">Logout</a>
</div>


    <!-- ========== MAIN CONTENT ========== -->
    <div class="content">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h3 class="fw-bold">Parent Dashboard</h3>
            <span class="text-muted">Welcome, <b>${parentName}</b></span>
        </div>

        <!-- SUMMARY -->
        <div class="row g-3 mb-4">

            <div class="col-md-4">
                <div class="card shadow-sm p-4">
                    <small class="text-muted">Student Attendance</small>
                    <h3>${attendance}%</h3>

                    <c:choose>
                        <c:when test="${attendance < 75}">
                            <span class="text-danger fw-semibold">⚠ Low Attendance</span>
                        </c:when>
                        <c:otherwise>
                            <span class="text-success fw-semibold">✔ Safe</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="col-md-8">
                <div class="card shadow-sm p-4">
                    <h6>Attendance Progress</h6>

                    <div class="progress mt-3" style="height: 22px;">
                        <div class="progress-bar bg-danger"
                             style="width: ${attendance}%;">
                            ${attendance}%
                        </div>
                    </div>

                    <small class="text-danger mt-2 d-block">
                        Minimum 75% attendance required
                    </small>
                </div>
            </div>

        </div>

        <!-- CHART -->
        <div class="card shadow-sm p-4 mb-4">
            <h5 class="mb-3">Monthly Attendance</h5>
            <canvas id="attendanceChart" height="110"></canvas>
        </div>
        
        <!-- SUBJECT-WISE ATTENDANCE -->
<div class="card shadow-sm p-4 mb-4">
    <h5 class="mb-3">Subject-wise Attendance</h5>

    <div class="row justify-content-center">
        <div class="col-md-6">
            <canvas id="subjectChart"></canvas>
        </div>
    </div>
</div>

        


    </div>
</div>

<!-- CHART JS -->
<script>
new Chart(document.getElementById('attendanceChart'), {
    type: 'bar',
    data: {
        labels: [<%= labels.toString() %>],
        datasets: [{
            label: 'Monthly Attendance (%)',
            data: [<%= values.toString() %>],
            backgroundColor: '#0d6efd',
            borderRadius: 8
        }]
    },
    options: {
        scales: {
            y: {
                beginAtZero: true,
                max: 100
            }
        }
    }
});
</script>
<script>
new Chart(document.getElementById('subjectChart'), {
    type: 'pie',
    data: {
        labels: [<%= subjectLabels.toString() %>],
        datasets: [{
            data: [<%= subjectValues.toString() %>],
            backgroundColor: [
                '#0d6efd',
                '#198754',
                '#ffc107',
                '#dc3545',
                '#6f42c1',
                '#20c997'
            ]
        }]
    },
    options: {
        plugins: {
            legend: {
                position: 'bottom'
            }
        }
    }
});
</script>


</body>
</html>
