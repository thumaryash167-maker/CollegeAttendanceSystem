<%@page import="com.assignments.ViewSubmissionsServlet.AssignmentSummary"%>
<%@page import="java.util.List"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%!
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>

<%
    String activePage = "submissions";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Assignment Submissions | College Attendance System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet" type="text/css"/>

    <style>
   .data-table th {
    background-color: #0d6efd; /* Bootstrap primary blue */
    color: #fff;
}


        .page-title {
            font-size: 1.6rem;
            font-weight: 600;
        }
    </style>
</head>

<body>

<div class="d-flex">

    <!-- ========== SIDEBAR (SAME AS OTHER TEACHER PAGES) ========== -->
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

    <!-- ========== MAIN CONTENT ========== -->
    <div class="main-content flex-grow-1 p-4 p-md-5">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4 pb-2 border-bottom">
            <h2 class="page-title text-primary">
                Assignment Submissions Summary
            </h2>

            
        </div>

        <%
            List<AssignmentSummary> assignmentData =
                    (List<AssignmentSummary>) request.getAttribute("assignmentData");

            if (assignmentData == null || assignmentData.isEmpty()) {
        %>
            <div class="alert alert-info text-center mt-4">
                You have not uploaded any assignments yet.
            </div>
        <%
            } else {
        %>

        <!-- TABLE CARD -->
        <div class="card shadow-sm p-4">

            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle data-table">
                    <thead>
                        <tr>
                            <th>Title</th>
                            <th>Subject</th>
                            <th>Due Date</th>
                            <th>Submissions</th>
                            <th>Students</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>

                    <tbody>
                        <%
                            for (AssignmentSummary summary : assignmentData) {

                                double submissionRate =
                                        (summary.totalStudents > 0)
                                        ? ((double) summary.totalSubmissions / summary.totalStudents) * 100
                                        : 0.0;

                                String statusBadge =
                                        (summary.dueDate.before(new java.util.Date())
                                                && summary.totalSubmissions < summary.totalStudents)
                                        ? "badge bg-danger"
                                        : (submissionRate >= 100)
                                            ? "badge bg-success"
                                            : "badge bg-warning text-dark";

                                String actionLink =
                                        "ViewIndividualSubmissions?assignmentId=" + summary.assignmentId;
                        %>
                        <tr>
                            <td><%= summary.title %></td>
                            <td><%= summary.subjectName %></td>
                            <td><%= summary.dueDate %></td>
                            <td><%= summary.totalSubmissions %></td>
                            <td><%= summary.totalStudents %></td>
                            <td>
                                <span class="<%= statusBadge %> px-2 py-1">
                                    <%= String.format("%.0f", submissionRate) %>%
                                </span>
                            </td>
                            <td>
                                <a href="<%= actionLink %>"
                                   class="btn btn-sm btn-primary">
                                    View Files
                                </a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

        <% } %>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
