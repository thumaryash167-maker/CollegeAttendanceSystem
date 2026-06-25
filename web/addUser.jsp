<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // Admin Master Template Variables
    String activePage = "manage_users"; // Highlight the Manage Users link
    String pageTitle = "Add New User";
    
    // Optional: Get messages from servlet redirect
    String error = request.getParameter("error");
    String message = request.getParameter("message");
    
    // Get Admin name from session for the welcome message
    String adminName = (String) session.getAttribute("adminName");
    if (adminName == null) adminName = "Admin";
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
        <h3 class="mb-4 text-center text-uppercase">ADMIN PANEL</h3> 
        
        <ul class="nav nav-pills flex-column">
            <li class="nav-item">
                <a href="admin.jsp" class="nav-link <%= getActiveClass(activePage, "dashboard") %>">Dashboard</a>
            </li>
            <li class="nav-item">
                <a href="ViewUsers" class="nav-link <%= getActiveClass(activePage, "manage_users") %>">Manage Users</a>
            </li>
            <li class="nav-item">
                <a href="Logout" class="nav-link text-danger">Logout</a> 
            </li>
        </ul>
    </div>
    <div class="main-content flex-grow-1 p-4 p-md-5">
        
        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark"><%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= adminName %></strong></span>
        </div>
        
        <% if (error != null) { %>
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <strong>Error:</strong> <%= error %>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        <% } else if (message != null) { %>
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <strong>Success!</strong> <%= message %>
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        <% } %>

        <div class="d-flex justify-content-center">
            <div class="card p-4 shadow-lg" style="width: 100%; max-width: 480px;">
                
                <h3 class="card-title text-center mb-4">User Details</h3>

                <form action="AddUser" method="post">
                    
                    <div class="mb-3">
                        <input type="text" name="fullName" class="form-control form-control-lg" placeholder="Full Name" required>
                    </div>
                    
                    <div class="mb-3">
                        <input type="email" name="email" class="form-control form-control-lg" placeholder="Email Address" required>
                    </div>

                    <div class="mb-3">
                        <input type="text" name="username" class="form-control form-control-lg" placeholder="Username" required>
                    </div>
                    
                    <div class="mb-3">
                        <input type="password" name="password" class="form-control form-control-lg" placeholder="Temporary Password" required>
                    </div>

                    <div class="mb-3">
                        <select name="role" class="form-select form-select-lg" required>
                            <option value="" disabled selected>Select Role</option>
                            <option value="ADMIN">Admin</option>
                            <option value="TEACHER">Teacher</option>
                            <option value="STUDENT">Student</option>
                        </select>
                    </div>
                    
                    <div class="mb-3">
                        <select name="status" class="form-select form-select-lg" required>
                            <option value="ACTIVE" selected>Active</option>
                            <option value="INACTIVE">Inactive</option>
                            <option value="BLOCKED">Blocked</option>
                        </select>
                    </div>

                    <button type="submit" class="btn btn-primary btn-lg w-100 mt-3">Create User</button>
                </form>
                
                <a href="admin.jsp" class="btn btn-outline-secondary mt-3">
                    ← Back to Dashboard
                </a>
            </div>
        </div>

    </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>