<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@page import="java.util.*"%>
<%@page import="java.time.*"%>

<%!
    public String getActiveClass(String currentPage, String targetPage) {
        String current = (currentPage == null) ? "dashboard" : currentPage;
        return current.equals(targetPage) ? "active" : "";
    }
%>

<%
    String currentSection = (String) request.getAttribute("section");
    if (currentSection == null) currentSection = request.getParameter("section");
    if (currentSection == null) currentSection = "dashboard";

    String pageTitle =
        currentSection.substring(0,1).toUpperCase() +
        currentSection.substring(1).toLowerCase();

    String studentName = "Student";
    if (session != null && session.getAttribute("fullName") != null) {
        studentName = session.getAttribute("fullName").toString();
    }

    Map<String,Integer> monthlyAttendanceData =
        (Map<String,Integer>) request.getAttribute("monthlyAttendanceData");
    if (monthlyAttendanceData == null) monthlyAttendanceData = new HashMap<>();

    Map<String,Integer> subjectWiseData =
        (Map<String,Integer>) request.getAttribute("subjectWiseData");
    if (subjectWiseData == null) subjectWiseData = new HashMap<>();

    Map<String,String> upcomingAssignments =
        (Map<String,String>) request.getAttribute("upcomingAssignments");
    if (upcomingAssignments == null) upcomingAssignments = new HashMap<>();

    String attendanceWarning = (String) request.getAttribute("attendanceWarning");

    int notificationCount = 0;
    if (request.getAttribute("notifications") != null) {
        notificationCount = ((List)request.getAttribute("notifications")).size();
    }
    request.setAttribute("notificationCount", notificationCount);

    String[] monthNames =
        {"","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};

    StringBuilder labelsBuilder = new StringBuilder("[");
    StringBuilder dataBuilder = new StringBuilder("[");

    boolean first = true;
    for (Map.Entry<String,Integer> e : monthlyAttendanceData.entrySet()) {
        if (!first) { labelsBuilder.append(","); dataBuilder.append(","); }
        int m = 1;
        try { m = Integer.parseInt(e.getKey()); } catch(Exception ex) {}
        labelsBuilder.append("'").append(monthNames[m]).append("'");
        dataBuilder.append(e.getValue());
        first = false;
    }
    labelsBuilder.append("]");
    dataBuilder.append("]");

    String chartLabels = labelsBuilder.toString();
    String chartData = dataBuilder.toString();
%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Student Portal | <%= pageTitle %></title>
<meta name="viewport" content="width=device-width, initial-scale=1">

<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<style>
body { font-family: system-ui; }
.sidebar { width:220px; min-height:100vh; border-right:1px solid #e6e6e6; }
.main-content { padding:24px; }
.section { display:none; }
.section.active { display:block; }
.nav-link.active { background:#0d6efd; color:#fff!important; }
.card { border-radius:6px; }
</style>
</head>

<body>

<div class="d-flex">

<!-- SIDEBAR -->
<div class="sidebar p-3">
    <h4 class="text-center mb-4">STUDENT</h4>
    <ul class="nav nav-pills flex-column">
        <li class="nav-item mb-1"><a class="nav-link <%=getActiveClass(currentSection,"dashboard")%>" href="ViewStudentDashboard">Dashboard</a></li>
        <li class="nav-item mb-1"><a class="nav-link <%=getActiveClass(currentSection,"subject")%>" href="ViewSubjectAttendance">Subject-wise</a></li>
        <li class="nav-item mb-1"><a class="nav-link <%=getActiveClass(currentSection,"assignments")%>" href="ViewStudentAssignments">Assignments</a></li>
        <li class="nav-item mb-1">
            <a class="nav-link <%=getActiveClass(currentSection,"notifications")%>" href="ViewStudentNotifications">
                Notifications
                <c:if test="${notificationCount > 0}">
                    <span class="badge bg-danger ms-2">${notificationCount}</span>
                </c:if>
            </a>
        </li>
        <li class="nav-item mb-1"><a class="nav-link <%=getActiveClass(currentSection,"services")%>" href="ViewStudentServices">Student Services</a></li>
        <li class="nav-item mb-1"><a class="nav-link <%=getActiveClass(currentSection,"profile")%>" href="ViewStudentProfile">Profile</a></li>
        <li class="nav-item mt-3"><a class="nav-link text-danger" href="Logout">Logout</a></li>
    </ul>
</div>

<!-- MAIN CONTENT -->
<div class="main-content flex-fill">

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="mb-0"><%= pageTitle %></h2>
    <div>Welcome, <strong><%= studentName %></strong></div>
</div>

<!-- DASHBOARD -->
<div id="dashboard" class="section <%=getActiveClass(currentSection,"dashboard")%>">

  <div class="row g-3 mb-4">

  <div class="col-md-3">
    <div class="card p-3">
      <small class="text-muted">Overall Attendance</small>
      <h4 class="mt-2">${overallAttendance}%</h4>
    </div>
  </div>

  <div class="col-md-3">
    <div class="card p-3">
      <small class="text-muted">Attendance Status</small>

      <c:choose>
        <c:when test="${attendanceRisk == 'LOW'}">
          <h6 class="text-danger mt-2">⚠ Attendance Risk</h6>
        </c:when>
        <c:otherwise>
          <h6 class="text-success mt-2">✔ Safe</h6>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <div class="col-md-3">
    <div class="card p-3">
      <small class="text-muted">Pending Assignments</small>
      <h4 class="mt-2">${pendingAssignments}</h4>
    </div>
  </div>

  <div class="col-md-3">
    <div class="card p-3">
      <small class="text-muted">Notifications</small>
      <h4 class="mt-2">${notificationCount}</h4>
    </div>
  </div>

</div>

    <div class="card p-4 mb-4">
  <h6>Attendance Progress</h6>

  <div class="progress mt-2" style="height:22px;">
    <div class="progress-bar
      ${overallAttendance < 75 ? 'bg-danger' : 'bg-success'}"
      style="width:${overallAttendance}%;">
      ${overallAttendance}%
    </div>
  </div>

  <c:if test="${overallAttendance < 75}">
    <small class="text-danger mt-2 d-block">
      Minimum 75% attendance required
    </small>
  </c:if>
</div>
    <div class="card p-4 mb-4">
    <h6>Monthly Attendance Trend</h6>
    <canvas id="monthlyAttendanceChart" style="max-height:260px;"></canvas>
</div>


    <div class="card p-4 mb-4">
  <h6>Next Assignment Due</h6>

  <c:choose>
    <c:when test="${empty nextAssignmentTitle}">
      <p class="text-muted">No upcoming assignments</p>
    </c:when>
    <c:otherwise>
      <strong>${nextAssignmentTitle}</strong><br>
      <small class="text-danger">Due: ${nextAssignmentDate}</small>
    </c:otherwise>
  </c:choose>
</div>


    <div class="row g-3 mt-4">
  <div class="col-md-3">
    <a href="ViewStudentAttendance" class="btn btn-outline-primary w-100">
      View Attendance
    </a>
  </div>

  <div class="col-md-3">
    <a href="ViewStudentAssignments" class="btn btn-outline-success w-100">
      Assignments
    </a>
  </div>

  <div class="col-md-3">
    <a href="ViewStudentServices" class="btn btn-outline-warning w-100">
      Apply Concession
    </a>
  </div>

  <div class="col-md-3">
    <a href="ViewStudentProfile" class="btn btn-outline-secondary w-100">
      Profile
    </a>
  </div>
    </div>

    <!-- DASHBOARD LOW ATTENDANCE TABLE -->


</div> <!-- ✅ FIX: dashboard properly closed -->

<!-- ATTENDANCE -->
<div id="attendance" class="section <%=getActiveClass(currentSection,"attendance")%>">
    <div class="card p-4 mb-4">
        <h5>Monthly Attendance Trend</h5>
        <canvas id="monthlyAttendanceChart"></canvas>
    </div>
</div>

<!-- SUBJECT -->
<div id="subject" class="section <%=getActiveClass(currentSection,"subject")%>">
    <div class="card p-4">
        <table class="table table-striped">
            <thead><tr><th>Subject</th><th>Attendance %</th></tr></thead>
            <tbody>
            <%
                if (!subjectWiseData.isEmpty()) {
                    for (Map.Entry<String,Integer> e : subjectWiseData.entrySet()) {
            %>
                <tr><td><%= e.getKey() %></td><td><%= e.getValue() %></td></tr>
            <%
                    }
                } else {
            %>
                <tr><td colspan="2" class="text-center">No data</td></tr>
            <%
                }
            %>
            </tbody>
        </table>
             <!-- 🔥 PIE CHART CARD (ADD THIS) -->
    <div class="card p-4">
        <h5 class="mb-3">Subject-wise Attendance Distribution</h5>
        <div style="
    width: 320px;
    height: 320px;
    margin: 0 auto;
">
    <canvas id="subjectPieChart"></canvas>
</div>

    </div>
             <!-- ✅ Pie chart wrapper -->
        
    </div>
</div>

<!-- ASSIGNMENTS -->
<div id="assignments" class="section <%=getActiveClass(currentSection,"assignments")%>">
    <div class="card p-4">
        <h5>Assignments</h5>
        <p class="text-muted">Assignment list loaded from servlet.</p>
    </div>
</div>

<!-- NOTIFICATIONS -->
<div id="notifications" class="section <%=getActiveClass(currentSection,"notifications")%>">
    <div class="card p-4">
        <h5>Notifications</h5>
        <ul class="list-group">
            <c:choose>
                <c:when test="${not empty notifications}">
                    <c:forEach var="n" items="${notifications}">
                        <li class="list-group-item">
                            <strong>${n.title}</strong><br>${n.message}
                        </li>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <li class="list-group-item">No notifications</li>
                </c:otherwise>
            </c:choose>
        </ul>
    </div>
</div>

<!-- SERVICES -->
<div id="services" class="section <%=getActiveClass(currentSection,"services")%>">
    <div class="card p-4">
        <h5>Student Services</h5>
        <a href="student_railway_concession.jsp" class="btn btn-primary mb-2">Apply Railway Concession</a>
        <button class="btn btn-secondary">Request Bonafide</button>
    </div>
</div>

<!-- PROFILE -->
<div id="profile" class="section <%=getActiveClass(currentSection,"profile")%>">
    <div class="card p-4">
        <h5>Profile</h5>
        <p><strong>Name:</strong> <%= studentName %></p>
        <p><strong>Class:</strong> <%= session.getAttribute("classId") %></p>
    </div>
</div>

<!-- REPORTS -->
<div id="reports" class="section <%=getActiveClass(currentSection,"reports")%>">
    <div class="card p-4">
        <h5>Reports</h5>
    </div>
</div>

</div>
</div>

<script>
function showSection(id){
    document.querySelectorAll('.section').forEach(s=>s.classList.remove('active'));
    const el=document.getElementById(id);
    if(el) el.classList.add('active');
}
window.onload=()=>showSection('<%=currentSection%>');

<% if(!monthlyAttendanceData.isEmpty()) { %>
new Chart(document.getElementById('monthlyAttendanceChart'), {
    type: 'bar',
    data: {
        labels: <%= chartLabels %>,
        datasets: [{
            label: 'Monthly Attendance (%)',
            data: <%= chartData %>,
            backgroundColor: 'rgba(75, 192, 192, 0.6)'
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                display: true
            }
        },
        scales: {
            y: {
                beginAtZero: true,
                max: 100
            }
        }
    }
});
<% } %>
<% if(!subjectWiseData.isEmpty()) { %>
const subjectLabels = [];
const subjectData = [];

<%
    for (Map.Entry<String,Integer> e : subjectWiseData.entrySet()) {
        if (e.getKey() != null) {
%>
subjectLabels.push("<%= e.getKey() %>");
subjectData.push(<%= e.getValue() %>);
<%
        }
    }
%>

new Chart(document.getElementById('subjectPieChart'), {
    type: 'pie',
    data: {
        labels: subjectLabels,
        datasets: [{
            data: subjectData,
            backgroundColor: [
                '#2563eb',
                '#16a34a',
                '#f59e0b',
                '#ef4444',
                '#8b5cf6',
                '#06b6d4'
            ],
            borderWidth: 1
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'bottom'
            },
            tooltip: {
                callbacks: {
                    label: function(context) {
                        return context.label + ": " + context.raw + "%";
                    }
                }
            }
        }
    }
});
<% } %>

</script>

</body>
</html>