<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // Teacher Master Template Variables
    String activePage = "profile"; // Highlight the Profile link
    String pageTitle = "Edit Teacher Profile";
    
    // Get Teacher name from session for the welcome message
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";

    // Message retrieval (Kept from original page)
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
    
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">TEACHER</h3>
        <ul class="nav nav-pills flex-column">
            <li class="nav-item"><a href="teacher.jsp" class="nav-link <%= getActiveClass(activePage, "dashboard") %>">Dashboard</a></li>
            <li class="nav-item"><a href="TakeAttendance" class="nav-link <%= getActiveClass(activePage, "attendance") %>">Mark Attendance</a></li>
            <li class="nav-item"><a href="ViewStudents" class="nav-link <%= getActiveClass(activePage, "students") %>">Students</a></li>
            <li class="nav-item"><a href="UploadAssignment" class="nav-link <%= getActiveClass(activePage, "upload") %>">Upload Assignment</a></li>
            <li class="nav-item"><a href="ViewSubmissions" class="nav-link <%= getActiveClass(activePage, "submissions") %>">Submissions</a></li>
            <li class="nav-item"><a href="ViewAttendanceReport" class="nav-link <%= getActiveClass(activePage, "reports") %>">Reports</a></li>
            <li class="nav-item"><a href="ViewTeacherProfile" class="nav-link <%= getActiveClass(activePage, "profile") %>">Profile</a></li>
            <li class="nav-item"><a href="Logout" class="nav-link text-danger">Logout</a></li>
        </ul>
    </div>
    <div class="main-content flex-grow-1 p-4 p-md-5">
        
        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark">✏️ <%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= teacherName %></strong></span>
        </div>
        
        <div class="d-flex justify-content-center">
            <div class="col-md-8 col-lg-7">
                <div class="card p-4 shadow-lg">
                    
                    <h3 class="card-title text-center mb-4 text-primary">Edit My Profile</h3>

                    <%  
                        if ("success".equals(message)) {
                    %>
                        <div class="alert alert-success">Profile updated successfully!</div>
                    <%  
                        } else if ("error".equals(message)) {
                    %>
                        <div class="alert alert-danger">Error updating profile. Please try again or check logs.</div>
                    <%  
                        }
                    %>
                    
                    <form action="EditTeacherProfile" method="POST">
                        
                        <input type="hidden" name="teacherId" value="<%= request.getAttribute("teacherId") %>">
                        <input type="hidden" name="userId" value="<%= request.getAttribute("userId") %>">

                        <div class="mb-3">
                            <label for="fullName" class="form-label">Full Name</label>
                            <input type="text" class="form-control" id="fullName" name="fullName" 
                                   value="<%= request.getAttribute("fullName") %>" required>
                        </div>

                        <div class="mb-3">
                            <label for="email" class="form-label">Email</label>
                            <input type="email" class="form-control" id="email" name="email" 
                                   value="<%= request.getAttribute("email") %>" required>
                        </div>
                        
                        <div class="mb-3">
                            <label for="username" class="form-label">Username</label>
                            <input type="text" class="form-control" id="username" name="username" 
                                   value="<%= request.getAttribute("username") %>" required>
                        </div>
                        
                        <hr>
                        
                        <h5 class="mt-4 mb-3">Change Password (Optional)</h5>
                        <div class="mb-3">
                            <label for="password" class="form-label">New Password</label>
                            <input type="password" class="form-control" id="password" name="password" placeholder="Leave blank to keep current password">
                        </div>

                        <div class="d-grid gap-2 mt-4">
                            <button type="submit" class="btn btn-success btn-lg">Save Changes</button>
                            <a href="ViewTeacherProfile" class="btn btn-outline-secondary">Cancel & Back to Profile</a>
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