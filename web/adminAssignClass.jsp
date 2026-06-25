<%@ page import="java.util.*" %>

<%
    // SECURITY
    if (session.getAttribute("role") == null ||
        !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendRedirect("login.html");
        return;
    }

    String activePage = "assign";
%>

<!DOCTYPE html>
<html>
<head>
    <title>Assign Student Class | Admin</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet">
</head>

<body>

<div class="d-flex">

    <!-- ? ADMIN SIDEBAR (SAME AS DASHBOARD) -->
    <div class="sidebar p-3">
        <h3 class="mb-4 text-center text-uppercase">ADMIN PANEL</h3>

        <ul class="nav nav-pills flex-column gap-2">
            <li class="nav-item">
                <a href="admin.jsp" class="nav-link">Dashboard</a>
            </li>

            <li class="nav-item">
                <a href="ViewUsers" class="nav-link">Manage Users</a>
            </li>

            <li class="nav-item">
                <a href="AssignStudentClass"
                   class="nav-link active">
                    Assign Student Class
                </a>
            </li>

            <li class="nav-item">
                <a href="ViewConcessionRequests" class="nav-link">
                    Railway Concession Requests
                </a>
            </li>
            
            <li class="nav-item">
                <a href="AdminPaymentHistory" class="nav-link <%= activePage.equals("manage_users") ? "active" : "" %>">Payment History</a>
            </li>

            <li class="nav-item mt-3">
                <a href="#" onclick="logout()" class="nav-link text-danger">
                    Logout
                </a>
            </li>
        </ul>
    </div>

    <!-- ? MAIN CONTENT -->
    <div class="main-content flex-grow-1 p-4 p-md-5">

        <!-- HEADER -->
        <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-2">
            <h2 class="mb-0">Assign Class & Division</h2>
            <span>Welcome, <strong>Admin</strong></span>
        </div>

        <!-- CARD -->
        <div class="card shadow-sm p-4" style="max-width: 900px;">

            <form method="post" action="AssignStudentClass" class="row g-3">

                <div class="col-md-4">
                    <label class="form-label fw-semibold">Student</label>
                    <select name="studentId" class="form-select" required>
                        <option value="">Select Student</option>
                        <% for (Map s : (List<Map>)request.getAttribute("students")) { %>
                            <option value="<%=s.get("id")%>">
                                <%=s.get("name")%>
                            </option>
                        <% } %>
                    </select>
                </div>

                <div class="col-md-4">
                    <label class="form-label fw-semibold">Class</label>
                    <select name="classId"
                            id="classSelect"
                            class="form-select"
                            onchange="loadDivisions(this.value)"
                            required>
                        <option value="">Select Class</option>
                        <% for (Map c : (List<Map>)request.getAttribute("classes")) { %>
                            <option value="<%=c.get("id")%>">
                                <%=c.get("name")%>
                            </option>
                        <% } %>
                    </select>
                </div>

                <div class="col-md-4">
                    <label class="form-label fw-semibold">Division</label>
                    <select name="divisionId" id="divisionSelect" class="form-select" required>
                        <option value="">Select Division</option>
                    </select>
                </div>

                <div class="col-12 mt-3">
                    <button class="btn btn-success px-4">
                        Assign Student
                    </button>
                </div>
            </form>
        </div>

    </div>
</div>

<!-- ? JS -->
<script>
function loadDivisions(classId) {
    const divisionSelect = document.getElementById("divisionSelect");

    divisionSelect.innerHTML = '<option value="">Loading...</option>';

    if (!classId) {
        divisionSelect.innerHTML = '<option value="">Select Division</option>';
        return;
    }

    fetch("GetDivisions?classId=" + classId)
        .then(response => response.json())
        .then(data => {
            divisionSelect.innerHTML = '<option value="">Select Division</option>';
            data.forEach(div => {
                const opt = document.createElement("option");
                opt.value = div.id;
                opt.textContent = div.name;
                divisionSelect.appendChild(opt);
            });
        });
}

function logout(){
    fetch('Logout', {method:'POST'})
        .then(() => window.location.href = "login.html");
}
</script>

</body>
</html>
