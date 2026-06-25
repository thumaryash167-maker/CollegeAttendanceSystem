<%@page import="java.util.List"%>
<%@page import="com.model.StudentAssignmentView"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if (session.getAttribute("role") == null ||
        !"STUDENT".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.html");
        return;
    }

    List<StudentAssignmentView> assignmentList =
        (List<StudentAssignmentView>) request.getAttribute("assignmentList");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>

<!DOCTYPE html>
<html>
<head>
    <title>My Assignments</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
       .sidebar {
    width: 220px;
    min-height: 100vh;
    background: #ffffff;
    border-right: 1px solid #e5e7eb;
}

.main-content {
    padding: 24px;
}

.nav-link {
    border-radius: 6px;
    margin-bottom: 4px;
}

.nav-link.active {
    background-color: #0d6efd;
    color: #fff !important;
}

    </style>
</head>

<body>
 <div class="d-flex">

    <!-- SIDEBAR -->
    <div class="sidebar p-3">
        <h4 class="text-center mb-4">STUDENT</h4>

        <ul class="nav nav-pills flex-column">
            <li class="nav-item mb-1">
                <a class="nav-link" href="ViewStudentDashboard">Dashboard</a>
            </li>

             
            <li class="nav-item mb-1">
                <a class="nav-link" href="ViewSubjectAttendance">Subject-Wise</a>
            </li>
            

            <li class="nav-item mb-1">
                <a class="nav-link active" href="ViewStudentAssignments">
                    Assignments
                </a>
            </li>
            
            
            <li class="nav-item mb-1">
                <a class="nav-link" href="ViewStudentNotifications">Notifications</a>
            </li>
            <li class="nav-item mb-1">
                <a class="nav-link" href="ViewStudentServices">Student Services</a>
            </li>




            <li class="nav-item mb-1">
                <a class="nav-link" href="ViewStudentProfile">Profile</a>
            </li>

            <li class="nav-item mt-3">
                <a class="nav-link text-danger" href="Logout">Logout</a>
            </li>
        </ul>
    </div>
    

    <!-- MAIN CONTENT -->
    <div class="main-content flex-fill">
    

<div class="container py-4">

    <h2 class="page-title mb-4">📝 My Assignments</h2>

    <div class="card shadow-sm p-4">

        <% if (errorMessage != null) { %>
            <div class="alert alert-danger text-center"><%= errorMessage %></div>

        <% } else if (assignmentList == null || assignmentList.isEmpty()) { %>

            <div class="text-center py-5">
                <h5>No Assignments Found</h5>
                <p class="text-muted">No assignments assigned yet.</p>
            </div>

        <% } else { %>

        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                <tr>
                    <th>#</th>
                    <th>Title</th>
                    <th>Subject</th>
                    <th>Due Date</th>
                    <th>Status</th>
                    <th>Grade</th>
                    <th>Actions</th>
                </tr>
                </thead>

                <tbody>
                <%
                    int count = 1;
                    for (StudentAssignmentView a : assignmentList) {

                        String status = a.getStatus() == null ? "PENDING" : a.getStatus();

                        String badgeClass =
                                status.equals("PENDING") ? "bg-danger" :
                                status.equals("SUBMITTED") ? "bg-warning text-dark" :
                                "bg-success";

                        // 🔥 FIXED ACTION FLOW
                        String actionLink = status.equals("PENDING")
                                ? "submitAssignment.jsp?assignmentId=" + a.getAssignmentId()
                                : "ViewSubmission?assignmentId=" + a.getAssignmentId();

                        String actionText = status.equals("PENDING") ? "Submit Now" : "View";
                %>

                <tr>
                    <td><%= count++ %></td>
                    <td><strong><%= a.getTitle() %></strong></td>
                    <td><%= a.getSubjectName() %></td>
                    <td><%= a.getDueDate() %></td>

                    <td>
    <span class="badge <%= badgeClass %>"><%= status %></span>

    <%-- Late submission indicator --%>
    <% if (a.isLate()) { %>
        <span class="badge bg-danger ms-1">Late</span>
    <% } %>
</td>


                    <td><%= a.getGrade() == null ? "--" : a.getGrade() %></td>

                    <td>

    <!-- DOWNLOAD -->
    <a href="DownloadAssignment?assignmentId=<%= a.getAssignmentId() %>"
       class="btn btn-outline-primary btn-sm">
       Download
    </a>

    <% if(status.equals("SUBMITTED")) { %>

        <button class="btn btn-secondary btn-sm" disabled>
            Submitted
        </button>

    <% } else { %>

        <a href="submitAssignment.jsp?assignmentId=<%= a.getAssignmentId() %>"
           class="btn btn-success btn-sm">
           Submit
        </a>

    <% } %>

</td>
                </tr>

                <% } %>
                </tbody>
            </table>
        </div>

        <% } %>

    </div>
</div>

</body>
</html>