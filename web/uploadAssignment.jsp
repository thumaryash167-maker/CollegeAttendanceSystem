<%@page import="java.util.List"%>
<%@page import="com.auth.TakeAttendanceServlet.SelectOption"%>
<%@page import="java.time.LocalDate"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%! 
    // Helper method to apply 'active' class to the current page link
    public String getActiveClass(String currentPage, String targetPage) {
        return currentPage.equals(targetPage) ? "active" : "";
    }
%>
<%
    // ===================================
    // DATA RETRIEVAL & SETUP
    // ===================================
    
    // Ensure the necessary lists are available (assuming UploadAssignmentServlet loads them)
    if (request.getAttribute("classes") == null) {
        response.sendRedirect("UploadAssignment");
        return;
    }
    
    // Teacher Master Template Variables
    String activePage = "upload"; // Highlight the Upload Assignment link
    String pageTitle = "Upload New Assignment";
    
    // Get Teacher name from session for the welcome message
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";

    // Assignment Form variables
    List<SelectOption> classes = (List<SelectOption>) request.getAttribute("classes");
    List<SelectOption> divisions = (List<SelectOption>) request.getAttribute("divisions");
    List<SelectOption> subjects = (List<SelectOption>) request.getAttribute("subjects");
    
    Integer selClass = (Integer) request.getAttribute("classId"); 
    Integer selDiv = (Integer) request.getAttribute("divisionId"); 
    
    // Check for messages/errors from the servlet (using request parameters is common for redirects)
    String message = request.getParameter("message");
    String error = request.getParameter("error");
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
            <li class="nav-item"><a href="UploadAssignment" class="nav-link <%= getActiveClass(activePage, "upload") %>">Upload Assignment</a></li>
            <li class="nav-item"><a href="ViewSubmissions" class="nav-link <%= getActiveClass(activePage, "submissions") %>">Submissions</a></li>
            <li class="nav-item"><a href="ViewAttendanceReport" class="nav-link <%= getActiveClass(activePage, "reports") %>">Reports</a></li>
            <li class="nav-item"><a href="ViewTeacherProfile" class="nav-link <%= getActiveClass(activePage, "profile") %>">Profile</a></li>
            <li class="nav-item"><a href="Logout" class="nav-link text-danger">Logout</a></li>
        </ul>
    </div>
    <div class="main-content flex-grow-1 p-4 p-md-5">
        
        <div class="d-flex justify-content-between align-items-center mb-5 pb-2 border-bottom">
            <h1 class="mb-0 text-dark">⬆️ <%= pageTitle %></h1>
            <span class="fs-5">Welcome, <strong class="text-primary-accent"><%= teacherName %></strong></span>
        </div>
        
        <div class="card p-4 shadow-sm">
            
            <%-- Check for messages/errors from the servlet --%>
            <% if (message != null) { %>
                <div class="alert alert-success"><%= message %></div>
            <% } else if (error != null) { %>
                <div class="alert alert-danger"><%= error %></div>
            <% } %>

            <form action="UploadAssignment" method="post" enctype="multipart/form-data" class="row g-4">
                
                <div class="col-md-6">
                    <label for="assignmentTitle" class="form-label fw-bold">Assignment Title</label>
                    <input type="text" id="assignmentTitle" name="title" class="form-control" placeholder="e.g., Final Java Project" required>
                </div>
                <div class="col-md-6">
                    <label for="dueDate" class="form-label fw-bold">Due Date</label>
                    <input type="date" id="dueDate" name="dueDate" class="form-control" value="<%= LocalDate.now().plusDays(7) %>" required>
                </div>
                

                <div class="col-md-4">
                    <label class="form-label fw-bold">Target Class</label>
                    <select name="classId" class="form-select" onchange="this.form.submit()" required>
                        <option value="">Select Class</option>
                        <% if (classes != null) {
                            for (SelectOption c : classes) {
                                String sel = (selClass != null && selClass.equals(c.getId())) ? "selected" : "";
                        %>
                            <option value="<%= c.getId() %>" <%= sel %>><%= c.getName() %></option>
                        <%  } } %>
                    </select>
                </div>

                <div class="col-md-4">
                    <label class="form-label fw-bold">Target Division</label>
                    <select name="divisionId" class="form-select" onchange="this.form.submit()" required>
                        <option value="">Select Division</option>
                        <% if (divisions != null) {
                            for (SelectOption d : divisions) {
                                String sel = (selDiv != null && selDiv.equals(d.getId())) ? "selected" : "";
                        %>
                            <option value="<%= d.getId() %>" <%= sel %>><%= d.getName() %></option>
                        <%  } } %>
                    </select>
                </div>

                <div class="col-md-4">
                    <label class="form-label fw-bold">Subject</label>
                    <select name="subjectId" class="form-select" required>
                        <option value="">Select Subject</option>
                        <% if (subjects != null) {
                            for (SelectOption s : subjects) {
                        %>
                            <option value="<%= s.getId() %>"><%= s.getName() %></option>
                        <%  } } %>
                    </select>
                </div>
                
                <div class="col-md-12">
                    <label for="assignmentFile" class="form-label fw-bold">Upload File (PDF/DOCX)</label>
                    <input type="file" id="assignmentFile" name="assignmentFile" class="form-control" accept=".pdf,.doc,.docx" required>
                </div>

                <div class="col-md-12">
                    <label for="assignmentDescription" class="form-label fw-bold">Description / Instructions</label>
                    <textarea id="assignmentDescription" name="description" class="form-control" rows="3" placeholder="Provide detailed instructions or grading criteria here..."></textarea>
                </div>

                <div class="col-12 mt-5 text-center">
                    <button type="submit" class="btn btn-success btn-lg px-5">Upload Assignment</button>
                </div>
            </form>
        </div>

    </div>
    </div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>