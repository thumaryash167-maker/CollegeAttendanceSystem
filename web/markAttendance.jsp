<%@page import="java.util.List"%>
<%@page import="com.model.Student"%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // Data retrieval (Kept from original page)
    List<Student> studentList = (List<Student>) request.getAttribute("studentList");
    String date = (String) request.getAttribute("date");
    int classId = (int) request.getAttribute("classId");
    int divisionId = (int) request.getAttribute("divisionId");
    int totalPeriods = (int) request.getAttribute("totalPeriods");

    // Security check logic and list check
    if (studentList == null || studentList.isEmpty() || date == null) {
        // Redirect if data is missing
        response.sendRedirect("teacher.jsp?error=No students found or session data missing.");
        return;
    }

    // Teacher Master Template Variables
    String activePage = "attendance"; // Highlight the Mark Attendance link
    String pageTitle = "Mark Attendance for " + date;
    
    // Get Teacher name from session for the welcome message
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";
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
            <li class="nav-item"><a href="TeacherDashboard" class="nav-link <%= getActiveClass(activePage, "dashboard") %>">Dashboard</a></li>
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
            <h1 class="mb-0 text-dark">✍️ Mark Attendance</h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= teacherName %></strong></span>
        </div>
        
        <div class="card p-4 shadow-sm">
            <h4 class="mb-3">Attendance for Class: **<%= classId %>** (Division: **<%= divisionId %>**) on **<%= date %>**</h4>
            <p class="text-muted fw-bold">Total Periods Today: **<%= totalPeriods %>**</p>
            <hr>
            
            <form action="SubmitAttendanceRecords" method="post">

                <input type="hidden" name="date" value="<%= date %>">
                <input type="hidden" name="classId" value="<%= classId %>">
                <input type="hidden" name="divisionId" value="<%= divisionId %>">
                <input type="hidden" name="totalPeriods" value="<%= totalPeriods %>">

                <div class="table-responsive mb-4">
                    <table class="table table-bordered table-striped align-middle">
                        <thead class="bg-primary text-white">
                        <tr>
                            <th>Student ID</th>
                            <th>Name</th>
                            <th>Status</th>
                            <th>Attended Periods</th>
                        </tr>
                        </thead>
                        <tbody>

                        <% for(Student s : studentList){ %>
                        <tr>
                            <td><%= s.getStudentId() %></td>
                            <td><%= s.getStudentName() %></td>

                            <td>
                                <select name="status_<%= s.getStudentId() %>" class="form-select" required>
                                    <option value="P">Present</option>
                                    <option value="A">Absent</option>
                                    <option value="L">Leave</option>
                                </select>
                            </td>

                            <td>
                                <input type="number"
                                        name="attended_periods_<%= s.getStudentId() %>"
                                        value="<%= totalPeriods %>"
                                        min="0"
                                        max="<%= totalPeriods %>"
                                        class="form-control"
                                        required>
                            </td>
                        </tr>
                        <% } %>

                        </tbody>
                    </table>
                </div>

                <button type="submit" class="btn btn-success btn-lg w-100">
                    Submit Attendance Records
                </button>

            </form>
        </div>

    </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>