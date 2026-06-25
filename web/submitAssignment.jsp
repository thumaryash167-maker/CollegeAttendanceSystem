<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    if (session.getAttribute("role") == null || 
        !"STUDENT".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.html");
        return;
    }

    String assignmentId = request.getParameter("assignmentId");
%>

<!DOCTYPE html>
<html>
<head>
    <title>Submit Assignment</title>

    <!-- Bootstrap -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            background: linear-gradient(135deg, #e3f2fd, #f8f9fa);
            font-family: 'Segoe UI', sans-serif;
        }

        .submit-card {
            max-width: 500px;
            margin: 80px auto;
            border-radius: 16px;
            border: none;
            box-shadow: 0 12px 30px rgba(0,0,0,0.12);
        }

        .submit-card h3 {
            font-weight: 700;
            color: #0d6efd;
        }

        .file-input {
            border: 2px dashed #0d6efd;
            padding: 30px;
            border-radius: 12px;
            background: #f8fbff;
            cursor: pointer;
        }

        .file-input:hover {
            background: #eef5ff;
        }

        .btn-submit {
            border-radius: 30px;
            padding: 10px 30px;
            font-weight: 600;
        }
    </style>
</head>

<body>

<div class="container">

    <div class="card submit-card">
        <div class="card-body p-4 text-center">

            <h3 class="mb-3">📤 Submit Assignment</h3>
            <p class="text-muted mb-4">
                Upload your completed assignment file below
            </p>

            <form action="SubmitAssignmentServlet" 
                  method="post" 
                  enctype="multipart/form-data">

                <!-- Assignment ID -->
                <input type="hidden" name="assignmentId" value="<%= assignmentId %>">

                <!-- File Upload -->
                <label class="file-input w-100 mb-4">
                    <input type="file" name="file" required hidden>
                    <div>
                        <h6 class="mb-1">📁 Choose File</h6>
                        <small class="text-muted">
                            PDF / DOC / DOCX / ZIP
                        </small>
                    </div>
                </label>

                <!-- Submit Button -->
                <button type="submit" class="btn btn-primary btn-submit w-100">
                    Submit Assignment
                </button>
            </form>

        </div>
    </div>

</div>

</body>
</html>
