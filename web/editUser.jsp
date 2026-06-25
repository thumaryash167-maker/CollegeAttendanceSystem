<%@ page import="com.model.User" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // ===================================
    // SECURITY & DATA RETRIEVAL
    // ===================================
    
    // Security Check (Role-Based Access Control)
    if (session.getAttribute("role") == null || !session.getAttribute("role").equals("ADMIN")) {
        response.sendRedirect("login.html");
        return;
    }
    
    // Get the User object passed by the Servlet
    User user = (User) request.getAttribute("userToEdit");
    if (user == null) {
        // Redirect if data is missing, ensuring a safe exit
        response.sendRedirect("ViewUsers?error=User data not available for editing.");
        return;
    }

    // Admin Master Template Variables
    String activePage = "manage_users"; // Highlight the Manage Users link
    String pageTitle = "Edit User: " + user.getFullName();
    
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
            <h1 class="mb-0 text-dark">⚙️ <%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= adminName %></strong></span>
        </div>
        
        <div class="d-flex justify-content-center">
            
            <div class="card p-4 shadow-lg" style="width: 100%; max-width: 480px;">
                
                <h3 class="card-title text-center mb-4">Editing: <%= user.getFullName() %></h3>

                <form action="EditUser" method="post">
                    
                    <input type="hidden" name="userId" value="<%= user.getUserId() %>">
                    
                    <div class="mb-3">
                        <label for="fullName" class="form-label">Full Name</label>
                        <input type="text" name="fullName" id="fullName" class="form-control form-control-lg" 
                               value="<%= user.getFullName() %>" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="email" class="form-label">Email Address</label>
                        <input type="email" name="email" id="email" class="form-control form-control-lg" 
                               value="<%= user.getEmail() %>" required>
                    </div>

                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <input type="text" name="username" id="username" class="form-control form-control-lg" 
                               value="<%= user.getUsername() %>" required>
                    </div>
                    
                    <div class="mb-3">
                        <label for="role" class="form-label">User Role</label>
                        <select name="role" id="role" class="form-select form-select-lg" required>
                            <option value="ADMIN" <%= user.getRole().equals("ADMIN") ? "selected" : "" %>>Admin</option>
                            <option value="TEACHER" <%= user.getRole().equals("TEACHER") ? "selected" : "" %>>Teacher</option>
                            <option value="STUDENT" <%= user.getRole().equals("STUDENT") ? "selected" : "" %>>Student</option>
                        </select>
                    </div>
                    
                    <div class="mb-3">
                        <label for="status" class="form-label">Account Status</label>
                        <select name="status" id="status" class="form-select form-select-lg" required>
                            <option value="ACTIVE" <%= user.getStatus().equals("ACTIVE") ? "selected" : "" %>>Active</option>
                            <option value="INACTIVE" <%= user.getStatus().equals("INACTIVE") ? "selected" : "" %>>Inactive</option>
                            <option value="BLOCKED" <%= user.getStatus().equals("BLOCKED") ? "selected" : "" %>>Blocked</option>
                        </select>
                    </div>

                    <button type="submit" class="btn btn-success btn-lg w-100 mt-3">Save Changes</button>
                    
                    <p class="text-center text-muted mt-2 mb-0">
                         <small>Password change is typically done via a separate function.</small>
                    </p>
                </form>
                
                <a href="ViewUsers" class="btn btn-outline-secondary mt-3">
                    ← Cancel and Back to User List
                </a>
            </div>
        </div>

    </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>