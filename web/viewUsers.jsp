<%@ page import="com.model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <%
    // Security Check (Role-Based Access Control)
    if (session.getAttribute("role") == null || !session.getAttribute("role").equals("ADMIN")) {
        response.sendRedirect("login.html");
        return;
    }
    %>
    
<meta charset="UTF-8">
<title>College Attendance System | View Users</title>

<style>
/* CSS STYLES (Copied from admin.jsp for consistency) */
*{margin:0;padding:0;box-sizing:border-box;font-family:Arial;}
body{background:#f4f6f9;} /* Removed display:flex to simplify standalone page */

.container{
    max-width: 1200px;
    margin: 40px auto;
    padding: 20px;
    background: white;
    border-radius: 10px;
    box-shadow: 0 4px 10px rgba(0,0,0,0.1);
}
h2{margin-bottom:20px; color:#0f172a;}
.back-btn{
    display: inline-block;
    padding: 10px 15px;
    background: #475569;
    color: white;
    text-decoration: none;
    border-radius: 6px;
    margin-bottom: 20px;
}
table{width:100%;border-collapse:collapse;margin-top:10px;}
th,td{padding:12px;border:1px solid #ddd;text-align:left;font-size: 14px;}
th{background:#f1f5f9; text-align: center;}
td{vertical-align: middle;}
.action-buttons{display:flex; gap: 5px; justify-content: center;}
.edit-btn{
    background:#2563eb;
    color:white;
    border:none;
    padding:6px 10px;
    border-radius:5px;
    cursor:pointer;
}
.delete-btn{
    background:#ef4444;
    color:white;
    border:none;
    padding:6px 10px;
    border-radius:5px;
    cursor:pointer;
}
</style>
</head>
<body>

<div class="container">
    <a href="admin.jsp" class="back-btn"> Back to Dashboard</a>
    <h2>All System Users</h2>

    <%
        // 1. Retrieve the list of users from the request attribute set by the servlet
        List<User> users = (List<User>) request.getAttribute("users");
        
        if (users == null || users.isEmpty()) {
            out.println("<p>No users found in the system.</p>");
        } else {
    %>
    
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Full Name</th>
                <th>Username</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <%
                // 2. Iterate through the list and display each user
                for (User user : users) {
            %>
            <tr>
                <td><%= user.getUserId() %></td>
                <td><%= user.getFullName() %></td>
                <td><%= user.getUsername() %></td>
                <td><%= user.getEmail() %></td>
                <td><%= user.getRole() %></td>
                <td><%= user.getStatus() %></td>
                <td>
                    <div class="action-buttons">
                        <a href="EditUser?id=<%= user.getUserId() %>" class="edit-btn">Edit</a>
                        
                       <form action="DeleteUser" method="post" style="display:inline;" onsubmit="return confirm('Are you sure you want to delete <%= user.getUsername() %>?');">
    <input type="hidden" name="userId" value="<%= user.getUserId() %>">
    <button type="submit" class="delete-btn">Delete</button>
</form>
                    </div>
                </td>
            </tr>
            <%
                }
            %>
        </tbody>
    </table>
    <%
        } // end of if (users != null)
    %>
    
</div>

</body>
</html>