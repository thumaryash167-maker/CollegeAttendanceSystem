<%@page import="java.util.*"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<h3>Student Submissions</h3>


<table class="table table-bordered">
    <thead>
        <tr>
            <th>#</th>
            <th>Student Name</th>
            <th>File</th>
            <th>Submitted On</th>
            <th>Action</th>
        </tr>
    </thead>

    <tbody>
    <%
        List<Map<String, Object>> list =
            (List<Map<String, Object>>) request.getAttribute("submissions");

        int i = 1;
        for (Map<String, Object> s : list) {
    %>
        <tr>
            <td><%= i++ %></td>
            <td><%= s.get("studentName") %></td>
            <td><%= s.get("fileName") %></td>
            <td><%= s.get("submittedOn") %></td>
            <td>
                <a href="DownloadStudentSubmission?submissionId=<%= s.get("submissionId") %>"
                   class="btn btn-primary btn-sm">
                   Download
                </a>
            </td>
        </tr>
    <% } %>
    </tbody>
</table>
