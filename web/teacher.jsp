<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.model.TodayLecture" %>

<%! 
    // Sidebar active helper (same pattern as Upload Assignment)
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>

<%
    // ======================
    // EXISTING LOGIC (UNCHANGED)
    // ======================
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";

    String activePage = "dashboard";   // highlight Dashboard
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Teacher Dashboard</title>

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet" type="text/css"/>
</head>

<body>

<div class="d-flex">

    <!-- ================= SIDEBAR (SAME AS UPLOAD ASSIGNMENT) ================= -->
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">TEACHER</h3>

        <ul class="nav nav-pills flex-column">
            <li class="nav-item">
                <a href="TeacherDashboard"
                   class="nav-link <%= getActiveClass(activePage, "dashboard") %>">
                    Dashboard
                </a>
            </li>

            <li class="nav-item">
                <a href="TakeAttendance"
                   class="nav-link <%= getActiveClass(activePage, "attendance") %>">
                    Mark Attendance
                </a>
            </li>


            <li class="nav-item">
                <a href="UploadAssignment"
                   class="nav-link <%= getActiveClass(activePage, "upload") %>">
                    Upload Assignment
                </a>
            </li>

            <li class="nav-item">
                <a href="ViewSubmissions"
                   class="nav-link <%= getActiveClass(activePage, "submissions") %>">
                    Submissions
                </a>
            </li>

            <li class="nav-item">
                <a href="ViewAttendanceReport"
                   class="nav-link <%= getActiveClass(activePage, "reports") %>">
                    Reports
                </a>
            </li>

            <li class="nav-item">
                <a href="ViewTeacherProfile"
                   class="nav-link <%= getActiveClass(activePage, "profile") %>">
                    Profile
                </a>
            </li>

            <li class="nav-item">
                <a href="Logout" class="nav-link text-danger">
                    Logout
                </a>
            </li>
        </ul>
    </div>

    <!-- ================= MAIN CONTENT ================= -->
    <div class="main-content flex-grow-1 p-4 p-md-5">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">

    <!-- LEFT: EMPTY OR PAGE TITLE -->
    <div>
        <h2 class="mb-0 text-muted">Dashboard</h2>
        <small class="text-muted">
            <%= request.getAttribute("todayDate") %>
        </small>
    </div>

    <!-- RIGHT: WELCOME + NAME -->
    <div class="text-end">
        <h5 class="mb-0">
            Welcome,
            <span class="fw-semibold text-primary">
                <%= session.getAttribute("fullName") %>
            </span>
        </h5>
        <small class="text-muted">Teacher</small>
    </div>

</div>


        <!-- ================= STATS ================= -->
        <div class="row g-3 mb-4">
            <div class="col-md-3">
                <div class="card stat-card p-3">
                    <h6>Total Classes</h6>
                    <h3><%= request.getAttribute("totalClasses") %></h3>
                </div>
            </div>

            <div class="col-md-3">
                <div class="card stat-card p-3">
                    <h6>Total Students</h6>
                    <h3><%= request.getAttribute("totalStudents") %></h3>
                </div>
            </div>

            <div class="col-md-3">
                <div class="card stat-card p-3">
                    <h6>Pending Grading</h6>
                    <h3 class="text-warning"><%= request.getAttribute("pendingGrading") %></h3>
                </div>
            </div>

            <div class="col-md-3">
                <div class="card stat-card p-3">
                    <h6>Late Submissions</h6>
                    <h3 class="text-danger"><%= request.getAttribute("lateSubmissions") %></h3>
                </div>
            </div>
        </div>

        <!-- ================= TODAY'S LECTURES ================= -->
        <div class="card main-card p-4 mb-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5>📅 Today’s Lectures</h5>
     

            </div>

            <table class="table table-bordered align-middle">
                <thead class="table-light">
    <tr>
        <th>Class</th>
        <th>Division</th>
        <th>Subject</th>
        <th>Time</th>
        <th>Status</th>
        <th>Action</th>   <!-- ✅ ADDED -->
    </tr>
</thead>
<tbody>
<%
    List<TodayLecture> lectures =
        (List<TodayLecture>) request.getAttribute("todayLectures");

    if (lectures == null || lectures.isEmpty()) {
%>
    <tr>
        <td colspan="6" class="text-center text-muted">
            No lectures scheduled for today
        </td>
    </tr>
<%
    } else {
        for (TodayLecture l : lectures) {
%>
    <tr>
        <td><%= l.getClassName() %></td>
        <td><%= l.getDivisionName() %></td>
        <td><%= l.getSubjectName() %></td>
        <td><%= l.getLectureTime() %></td>
        <td>
            <span class="badge bg-success">
                <%= l.getStatus() %>
            </span>
        </td>
        <td>
            <a href="TakeAttendance?scheduleId=<%= l.getScheduleId() %>"
               class="btn btn-success btn-sm">
                Mark Attendance
            </a>
        </td>
    </tr>
<%
        }
    }
%>
</tbody>

            
            </table>
        </div>

        <!-- ================= QUICK ACTIONS & ALERTS ================= -->
        <div class="row g-3">
            <div class="col-md-6">
                <div class="card p-4">
                    <h6>⚡ Quick Actions</h6>
                    <div class="d-grid gap-2 mt-3">
                        <a href="UploadAssignment" class="btn btn-outline-primary">Upload Assignment</a>
                        <a href="ViewSubmissions" class="btn btn-outline-secondary">View Submissions</a>
                        <a href="ViewAttendanceReport" class="btn btn-outline-dark">View Reports</a>
                    </div>
                </div>
            </div>

            <div class="col-md-6">
                <div class="card p-4 border-danger">
                    <h6 class="text-danger">🚨 Alerts</h6>
                    <ul class="mt-3">
                        <li><%= request.getAttribute("pendingGrading") %> assignments pending grading</li>
                        <li><%= request.getAttribute("lateSubmissions") %> late submissions received</li>
                        <li>Attendance below 75% detected</li>
                    </ul>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
