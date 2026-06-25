<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%!
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>

<%
    String activePage = "profile";
    String pageTitle = "Edit Student Profile";

    String studentName = (String) session.getAttribute("studentName");
    if (studentName == null) studentName = "Student";

    String message = request.getParameter("message");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= pageTitle %> | College Attendance System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet" type="text/css"/>
</head>

<body>

<div class="d-flex">

    <!-- STUDENT SIDEBAR -->
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">STUDENT</h3>
        <ul class="nav nav-pills flex-column">
            <li class="nav-item"><a href="student.jsp" class="nav-link <%= getActiveClass(activePage,"dashboard") %>">Dashboard</a></li>
            <li class="nav-item"><a href="ViewStudentAttendance" class="nav-link">Attendance</a></li>
            <li class="nav-item"><a href="ViewSubjectAttendance" class="nav-link">Subject-wise</a></li>
            <li class="nav-item"><a href="ViewStudentAssignments" class="nav-link">Assignments</a></li>
            <li class="nav-item"><a href="student.jsp?section=reports" class="nav-link">Reports</a></li>
            <li class="nav-item"><a href="ViewStudentAttendance?section=notifications" class="nav-link">Notifications</a></li>
            <li class="nav-item"><a href="ViewStudentServices" class="nav-link">Student Services</a></li>
            <li class="nav-item"><a href="ViewStudentProfile" class="nav-link <%= getActiveClass(activePage,"profile") %>">Profile</a></li>
            <li class="nav-item"><a href="Logout" class="nav-link text-danger">Logout</a></li>
        </ul>
    </div>

    <!-- MAIN CONTENT -->
    <div class="main-content flex-grow-1 p-4 p-md-5">

        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark">✏️ <%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= studentName %></strong></span>
        </div>

        <div class="d-flex justify-content-center">
            <div class="col-md-8 col-lg-7">
                <div class="card p-4 shadow-lg">

                    <h3 class="card-title text-center mb-4 text-primary">Edit My Profile</h3>

                    <% if ("success".equals(message)) { %>
                        <div class="alert alert-success">Profile updated successfully!</div>
                    <% } else if ("error".equals(message)) { %>
                        <div class="alert alert-danger">Error updating profile.</div>
                    <% } %>

                    <form action="EditStudentProfile" method="POST">

                        <input type="hidden" name="studentId" value="<%= request.getAttribute("studentId") %>">
                        <input type="hidden" name="userId" value="<%= request.getAttribute("userId") %>">

                        <div class="mb-3">
                            <label class="form-label">Full Name</label>
                            <input type="text" class="form-control" name="fullName"
                                   value="<%= request.getAttribute("fullName") %>" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input type="email" class="form-control" name="email"
                                   value="<%= request.getAttribute("email") %>" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Username</label>
                            <input type="text" class="form-control" name="username"
                                   value="<%= request.getAttribute("username") %>" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Roll No</label>
                            <input type="text" class="form-control" name="rollNo"
                                   value="<%= request.getAttribute("rollNo") %>" readonly>
                        </div>

                        <hr>

                        <h5 class="mt-4 mb-3">Change Password (Optional)</h5>
                        <input type="password" class="form-control mb-3"
                               name="password" placeholder="Leave blank to keep current password">

                        <div class="d-grid gap-2 mt-4">
                            <button type="submit" class="btn btn-success btn-lg">Save Changes</button>
                            <a href="ViewStudentProfile" class="btn btn-outline-secondary">Cancel</a>
                        </div>

                    </form>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
