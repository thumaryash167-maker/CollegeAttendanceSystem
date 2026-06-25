<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
    <title>Student Profile</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

    <style>
        body { background-color: #f8f9fa; }

        .sidebar {
            width: 240px;
            min-height: 100vh;
            background: #ffffff;
            border-right: 1px solid #dee2e6;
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

    <!-- SIDEBAR -->
    <div class="sidebar p-3">
        <h5 class="mb-4">PARENT</h5>

        <a href="ParentDashboard">Dashboard</a>
        <a href="ParentStudentProfile" class="active">Student Profile</a>
        <a href="ViewParentNotifications">Notifications</a>
        <a href="ParentFees">Fees</a>

        <hr>
        <a href="Logout" class="text-danger">Logout</a>
    </div>

    <!-- MAIN CONTENT -->
    <div class="content">

    <!-- HEADER -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3 class="fw-bold">Student Profile</h3>
        
    </div>

    <!-- STUDENT DETAILS CARD -->
    <div class="row">
        <div class="col-md-6">
            <div class="card shadow-sm p-4">
                <h5 class="fw-bold mb-3">Student Details</h5>

          <table class="table table-borderless mb-0">
    <tr>
        <th class="text-muted" style="width: 35%;">Name</th>
        <td class="fw-semibold">
            ${student.studentName}
        </td>
    </tr>

    <tr>
        <th class="text-muted">Roll No</th>
        <td>
            ${student.rollNo}
        </td>
    </tr>

    <tr>
        <th class="text-muted">Email</th>
        <td>
            ${student.email}
        </td>
    </tr>

    <tr>
        <th class="text-muted">Class</th>
        <td>
            ${student.className}
        </td>
    </tr>

    <tr>
        <th class="text-muted">Division</th>
        <td>
            ${student.divisionName}
        </td>
    </tr>
    
    <tr>
    <th class="text-muted">Academic Year</th>
    <td>
        ${student.academicYear}
    </td>
    </tr>


    <tr>
        <th class="text-muted">Parent Name</th>
        <td>
            ${student.parentName}
        </td>
    </tr>

    <tr>
        <th class="text-muted">Contact</th>
        <td>
            ${student.parentContact}
        </td>
    </tr>
</table>


            </div>
        </div>
    </div>

</div>


</body>
</html>
