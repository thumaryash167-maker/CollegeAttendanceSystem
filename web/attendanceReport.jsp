<%@page import="com.reporting.ViewAttendanceReportServlet.ReportRow"%>
<%@page import="java.util.List"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // Teacher Master Template Variables
    String activePage = "reports"; // Highlight the Reports link
    String pageTitle = "Attendance Summary Report";
    
    // Get Teacher name from session for the welcome message
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";
    
    // Data retrieval (Kept from original page)
    List<ReportRow> reportData = (List<ReportRow>) request.getAttribute("reportData");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= pageTitle %> | College Attendance System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    
    <link href="css/style.css" rel="stylesheet" type="text/css"/>
    
    <style>
        /* Specific report styling (Kept for clarity, though much can be handled by style.css) */
        .data-table th { 
            background-color: #007bff;
            color: white; 
        }
        .table-danger td {
            font-weight: 600; /* Emphasize short attendance rows */
        }
    </style>
</head>

<body>

<div class="d-flex">
    
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">TEACHER</h3>
        <ul class="nav nav-pills flex-column">
            <li class="nav-item"><a href="TeacherDashboard" class="nav-link <%= getActiveClass(activePage, "dashboard") %>">Dashboard</a></li>
            <li class="nav-item"><a href="TakeAttendance" class="nav-link <%= getActiveClass(activePage, "attendance") %>">Mark Attendance</a></li>
            <li class="nav-item"><a href="UploadAssignment" class="nav-link <%= getActiveClass(activePage, "upload") %>">Upload Assignment</a></li>
            <li class="nav-item"><a href="ViewSubmissions" class="nav-link <%= getActiveClass(activePage, "submissions") %>">Submissions</a></li>
            <li class="nav-item"><a href="ViewAttendanceReport" class="nav-link <%= getActiveClass(activePage, "reports") %>">Reports</a></li>
            <li class="nav-item"><a href="ViewTeacherProfile" class="nav-link <%= getActiveClass(activePage, "profile") %>">Profile</a></li>
            <li class="nav-item"><a href="Logout" class="nav-link text-danger">Logout</a></li>
        </ul>
    </div>
    <div class="main-content flex-grow-1 p-4 p-md-5">
        
        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark"> <%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= teacherName %></strong></span>
        </div>
        
        <% 
            if (reportData == null || reportData.isEmpty()) { 
        %>
            <div class="alert alert-warning text-center mt-4 p-4">
                <h4 class="alert-heading">No Records Found</h4>
                No attendance records found yet for classes you have taught.
            </div>
        <% 
            } else { 
        %>
            <div class="card p-4 shadow-sm">
                <h5 class="mb-4 text-primary">Detailed Subject-wise Student Attendance</h5>
                <div class="table-responsive">
                    <table class="table table-striped table-hover data-table align-middle">
                        <thead>
                            <tr>
                                <th>Roll No.</th>
                                <th>Student Name</th>
                                <th>Class</th>
                                <th>Subject</th>
                                <th>Attended</th>
                                <th>Total Classes</th>
                                <th>Percentage</th>
                                <th>Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%  
                                for (ReportRow row : reportData) {
                                    // Use standard Bootstrap class for row highlighting
                                    String percentClass = (row.percentage < 75) ? "table-danger" : ""; 
                            %>
                                <tr class="<%= percentClass %>">
                                    <td><%= row.rollNo %></td>
                                    <td><%= row.studentName %></td>
                                    <td><%= row.className %></td>
                                    <td><%= row.subjectName %></td>
                                    <td><%= row.attended %></td>
                                    <td><%= row.total %></td>
                                    <td class="fw-bold"><%= String.format("%.2f", row.percentage) %>%</td>
                                    <td>
                                        <% if (row.percentage < 75) { %>
                                            <span class="badge bg-danger">Short Attendance</span>
                                        <% } else { %>
                                            <span class="badge bg-success">Satisfactory</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <%  
                                } 
                            %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% 
            } 
        %>
        
    </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>