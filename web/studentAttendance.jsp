<%@ page import="java.util.*,com.model.StudentAttendance" %>
<html>
<head>
<title>My Attendance</title>
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body>

<h2>Daily Attendance</h2>

<table border="1" width="100%">
    <tr>
        <th>Date</th>
        <th>Subject ID</th>
        <th>Attended</th>
        <th>Total</th>
        <th>Status</th>
    </tr>

<%
    List<StudentAttendance> list =
        (List<StudentAttendance>) request.getAttribute("attendanceList");

    for(StudentAttendance a : list) {
%>
<tr>
    <td><%= a.getDate() %></td>
    <td><%= a.getSubjectId() %></td>
    <td><%= a.getAttendedPeriods() %></td>
    <td><%= a.getTotalPeriods() %></td>
    <td><%= a.getStatus() %></td>
</tr>
<% } %>

</table>

<h2>Monthly Attendance Graph</h2>

<canvas id="attendanceChart" width="400" height="200"></canvas>

<%
    Map<String,Integer> map =
        (Map<String,Integer>) request.getAttribute("monthlyAttendance");

    String labels = "";
    String data = "";

    for(String key : map.keySet()) {
        labels += "'" + key + "',";
        data += map.get(key) + ",";
    }
%>

<script>
var ctx = document.getElementById("attendanceChart").getContext("2d");
new Chart(ctx, {
    type: "bar",
    data: {
        labels: [<%= labels %>],
        datasets: [{
            label: "Attendance",
            data: [<%= data %>]
        }]
    }
});
</script>

</body>
</html>
