<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head>
    <title>Add Lecture Schedule</title>
</head>
<body>

<h2>Add Lecture Schedule</h2>

<form action="AddLectureScheduleServlet" method="post">

    Date:
    <input type="date" name="lecture_date" required><br><br>

    Start Time:
    <input type="time" name="start_time" required><br><br>

    Total Periods:
    <input type="number" name="total_periods" min="1" required><br><br>

    Class:
    <select name="class_id" required>
        <option value="">Select Class</option>
        <!-- fill from DB -->
    </select><br><br>

    Division:
    <select name="division_id" required>
        <option value="">Select Division</option>
    </select><br><br>

    Subject:
    <select name="subject_id" required>
        <option value="">Select Subject</option>
    </select><br><br>

    <input type="submit" value="Save Schedule">

</form>

</body>
</html>
