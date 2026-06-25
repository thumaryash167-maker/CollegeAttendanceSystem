<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    // 1. SECURITY CHECK: Ensures only logged-in Admins can access the page.
    if (session.getAttribute("role") == null || !session.getAttribute("role").equals("ADMIN")) {
        response.sendRedirect("login.html");
        return;
    }
    
    // Set variables for dynamic highlighting (like in the master template)
    String activePage = "dashboard";
    String pageTitle = "Admin Dashboard";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= pageTitle %> | College Attendance System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet" type="text/css"/>
    
    <link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@400;600;700;900&display=swap" rel="stylesheet">
</head>

<body onload="loadDashboardData()">
    
<div class="d-flex">
    
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">ADMIN PANEL</h3> 
        
        <ul class="nav nav-pills flex-column">
            <li class="nav-item">
                <a href="admin.jsp" class="nav-link <%= activePage.equals("dashboard") ? "active" : "" %>">Dashboard</a>
            </li>
            <li class="nav-item">
                <a href="ViewUsers" class="nav-link <%= activePage.equals("manage_users") ? "active" : "" %>">Manage Users</a>
            </li>
            <li class="nav-item">
    <a href="AssignStudentClass"
       class="nav-link <%= activePage.equals("assign_class") ? "active" : "" %>">
        Assign Student Class
    </a>
</li>

            <li class="nav-item">
                <a class="nav-link" href="ViewConcessionRequests">Railway Concession Requests
    </a>
</li>
<li class="nav-item">
                <a href="AdminPaymentHistory" class="nav-link <%= activePage.equals("manage_users") ? "active" : "" %>">Payment History</a>
            </li>



            <li class="nav-item">
                <a href="#" onclick="logout()" class="nav-link text-danger">Logout</a>
            </li>
        </ul>
    </div>
    <div class="main-content flex-grow-1 p-4 p-md-5">
        
        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark"><%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent">Admin</strong></span>
        </div>
        
        <% 
            // SUCCESS MESSAGE DISPLAY
            String msg = request.getParameter("message");
            if (msg != null) {
                // Using Bootstrap success alert for attractive message display
                out.println("<div class='alert alert-success alert-dismissible fade show' role='alert'>");
                out.println("<strong>Success!</strong> " + msg);
                out.println("<button type='button' class='btn-close' data-bs-dismiss='alert' aria-label='Close'></button>");
                out.println("</div>");
            }
        %>
        
        <div class="row kpi-row mb-5">
            
            <div class="col-md-4">
                <div class="card p-4">
                    <p class="text-uppercase text-secondary mb-1">Total Students</p>
                    <p id="studentCount" class="kpi-value text-primary-accent">...</p>
                    <small class="text-muted">Total registered student accounts.</small>
                </div>
            </div>
            
            <div class="col-md-4">
                <div class="card p-4">
                    <p class="text-uppercase text-secondary mb-1">Total Teachers</p>
                    <p id="teacherCount" class="kpi-value text-success-accent">...</p>
                    <small class="text-muted">Total active teacher accounts.</small>
                </div>
            </div>
            
            <div class="col-md-4">
                <div class="card p-4 bg-light">
                    <p class="text-uppercase text-secondary mb-1">System Status</p>
                    <p class="kpi-value" style="font-size: 2rem;">Online</p>
                    <small class="text-muted">Database connection stable.</small>
                </div>
            </div>
            
        </div>
        
        <div class="card p-4 mb-4">
            <h3>User Management Actions</h3>
            <div class="d-flex gap-3 mt-3">
                <a href="addUser.jsp" class="btn btn-success btn-lg">
                    ➕ Add New User
                </a>
                
                <a href="ViewUsers" class="btn btn-primary btn-lg">
                    📋 View All Users
                </a>
            </div>
        </div>

    </div>
    </div>

<script>
    // 2. LOGOUT FUNCTION (Unchanged)
    function logout(){
        fetch('Logout', {method: 'POST'}) 
        .then(response => {
            window.location.href = "login.html";
        })
        .catch(error => console.error('Logout failed:', error));
    }

    // 3. AJAX FUNCTION to fetch and update live counts (Unchanged)
    async function loadDashboardData() {
        document.getElementById("studentCount").innerHTML = "Loading...";
        document.getElementById("teacherCount").innerHTML = "Loading...";
        
        try {
            const response = await fetch('DashboardData');
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            
            const data = await response.json();
            
            if (data.success) {
                document.getElementById("studentCount").innerHTML = data.studentCount;
                document.getElementById("teacherCount").innerHTML = data.teacherCount;
            } else {
                console.error("Server reported failure:", data.message);
                document.getElementById("studentCount").innerHTML = "Err";
                document.getElementById("teacherCount").innerHTML = "Err";
            }
        } catch (error) {
            console.error("Error fetching dashboard data:", error);
            document.getElementById("studentCount").innerHTML = "N/A";
            document.getElementById("teacherCount").innerHTML = "N/A";
        }
    }
</script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>