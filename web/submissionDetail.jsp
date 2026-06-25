<%@page import="com.assignments.ViewIndividualSubmissionsServlet.SubmissionDetail"%>
<%@page import="java.util.List"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.net.URLEncoder"%>
<%@page import="java.nio.charset.StandardCharsets"%>

<!DOCTYPE html>
<html>
<head>
    <title>Individual Submissions</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .detail-container { margin-top: 30px; }
        .data-table th { background-color: #007bff; color: white; }
    </style>
     <link href="css/style.css" rel="stylesheet" type="text/css"/>
</head>
<body>
    <div class="container detail-container">
        <h2 class="mb-4">Submissions for Assignment ID: <%= request.getAttribute("assignmentId") %></h2>
        
        <% 
            List<SubmissionDetail> details = (List<SubmissionDetail>) request.getAttribute("submissionDetails");
            if (details == null || details.isEmpty()) {
        %>
            <div class="alert alert-warning text-center">No student submissions have been recorded for this assignment yet.</div>
        <%
            } else {
        %>
            <div class="table-responsive">
                <table class="table table-striped data-table">
                    <thead>
                        <tr>
                            <th>Roll No. / Student Name</th>
                            <th>Submitted File</th>
                            <th>Submitted On</th>
                            <th>Action</th>
                            <th>Grade/Feedback (Future)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% 
                            for (SubmissionDetail detail : details) {
                                // --- CRITICAL FIX: URL Encoding and URL Creation must be here ---
                                String rawPath = detail.submissionPath;
                                String rawFilename = detail.filename;

                                // URL Encode the path and filename to fix the HTTP 400 error
                                String encodedPath = URLEncoder.encode(rawPath, StandardCharsets.UTF_8.toString());
                                String encodedFilename = URLEncoder.encode(rawFilename, StandardCharsets.UTF_8.toString());
                                
                                String downloadUrl = "DownloadSubmission?path=" + encodedPath + "&filename=" + encodedFilename;
                                // --- End CRITICAL FIX ---
                        %>
                            <tr>
                                <td><%= detail.rollNo %> - <%= detail.studentName %></td>
                                <td><%= detail.filename %></td>
                                <td><%= detail.submittedOn %></td>
                                
                                <td>
                                    <a href="<%= downloadUrl %>" class="btn btn-sm btn-success">
                                        ⬇️ Download
                                    </a>
                                </td>
                                
                                <td>
                                    <a href="#" class="btn btn-sm btn-outline-info disabled">Grade</a>
                                </td>
                            </tr>
                        <% 
                            } 
                        %>
                    </tbody>
                </table>
            </div>
        <%
            }
        %>
        <a href="ViewSubmissions" class="btn btn-secondary mt-3">← Back to Summary</a>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>