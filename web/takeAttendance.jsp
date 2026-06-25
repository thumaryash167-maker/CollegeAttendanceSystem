<%@page import="java.util.List"%>
<%@page import="com.model.Student"%>
<%@page import="com.auth.TakeAttendanceServlet.SelectOption"%>
<%@page import="java.time.LocalDate"%>
<%@page import="java.time.LocalTime"%>
<%@page import="java.time.format.DateTimeFormatter"%>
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

    // if classes attribute missing (someone opened JSP directly), redirect to servlet
    if (request.getAttribute("classes") == null) {
        response.sendRedirect("TakeAttendance");
        return;
    }
    
    // Teacher Master Template Variables
    String activePage = "attendance"; // Highlight the Mark Attendance link
    String pageTitle = "Mark Attendance";
    
    // Get Teacher name from session for the welcome message
    String teacherName = (String) session.getAttribute("teacherName");
    if (teacherName == null) teacherName = "Teacher";

    // Attendance Form variables (Keeping existing logic)
    String dateVal = request.getAttribute("lectureDate") != null
            ? request.getAttribute("lectureDate").toString()
            : LocalDate.now().toString();
    
    String timeVal = request.getAttribute("lectureTime") != null
            ? request.getAttribute("lectureTime").toString()
            : LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

    Object tp = request.getAttribute("totalPeriods");
    String tpVal = tp != null ? tp.toString() : "2";
    // Parse once here for easy JS access (and table check)
    int totalPeriods = Integer.parseInt(tpVal); 
    
    List<SelectOption> classes = (List<SelectOption>) request.getAttribute("classes");
    Integer selClass = (Integer) request.getAttribute("classId"); 
    
    List<SelectOption> divisions = (List<SelectOption>) request.getAttribute("divisions");
    Integer selDiv = (Integer) request.getAttribute("divisionId"); 
    
    List<SelectOption> subjects = (List<SelectOption>) request.getAttribute("subjects");
    Integer selSub = (Integer) request.getAttribute("subjectId"); 

    List<Student> studentList = (List<Student>) request.getAttribute("studentList");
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
           
        </div>
        
        <div class="card p-4 shadow-sm mb-5">
            <h4 class="card-title mb-4 text-primary">Select Lecture Details</h4>

            <form id="lectureForm" action="TakeAttendance" method="post" class="row g-3">

    <!-- 🔥 KEEP scheduleId during auto-submit -->
    <input type="hidden" name="scheduleId"
           value="<%= request.getParameter("scheduleId") != null ? request.getParameter("scheduleId") : "" %>">

    <div class="col-md-3">
        <label class="form-label fw-bold">Date</label>
        <input type="date" name="lectureDate" class="form-control"
               value="<%= dateVal %>" required>
    </div>

    <div class="col-md-3">
        <label class="form-label fw-bold">Lecture Time</label>
        <input type="time" name="lectureTime" class="form-control"
               value="<%= timeVal %>" required>
    </div>

    <div class="col-md-2">
        <label class="form-label fw-bold">Total Periods</label>
        <input type="number" name="totalPeriods" id="totalPeriods"
               min="1" class="form-control"
               value="<%= tpVal %>" required>
    </div>

    <div class="col-md-4">
        <label class="form-label fw-bold">Class</label>
        <select name="classId" class="form-select"
                onchange="this.form.submit()" required>
            <option value="">Select Class</option>
            <% for (SelectOption c : classes) { %>
                <option value="<%= c.getId() %>"
                    <%= (selClass != null && selClass.equals(c.getId())) ? "selected" : "" %>>
                    <%= c.getName() %>
                </option>
            <% } %>
        </select>
    </div>

    <div class="col-md-4">
        <label class="form-label fw-bold">Division</label>
        <select name="divisionId" class="form-select">
            <option value="">Select Division</option>
            <% if (divisions != null) {
                for (SelectOption d : divisions) { %>
                    <option value="<%= d.getId() %>"
                        <%= (selDiv != null && selDiv.equals(d.getId())) ? "selected" : "" %>>
                        <%= d.getName() %>
                    </option>
            <% } } %>
        </select>
    </div>

    <div class="col-md-4">
        <label class="form-label fw-bold">Subject</label>
        <select name="subjectId" class="form-select">
            <option value="">Select Subject</option>
            <% if (subjects != null) {
                for (SelectOption s : subjects) { %>
                    <option value="<%= s.getId() %>"
                        <%= (selSub != null && selSub.equals(s.getId())) ? "selected" : "" %>>
                        <%= s.getName() %>
                    </option>
            <% } } %>
        </select>
    </div>

    <div class="col-12 mt-4">
        <button type="submit" class="btn btn-primary btn-lg">
            Proceed to Mark Attendance
        </button>
    </div>
</form>


                       
        </div>

        <% if (studentList != null && !studentList.isEmpty()) { %>
        <div class="card p-4 shadow-sm">
            
    <div>
        <h4 class="card-title mb-1 text-success">Mark Student Status</h4>
        <p class="text-muted mb-0">
            Class/Division selected. Fill out the attendance below and click submit.
        </p>
    </div>
    <div class="text-end mb-3">
    <button type="button" class="btn btn-outline-success me-2" onclick="markAll('P')">
         All Present
    </button>
    <button type="button" class="btn btn-outline-danger" onclick="markAll('A')">
         All Absent
    </button>
</div>


</div>


            <form action="SubmitAttendance" method="post">
                <input type="hidden" name="scheduleId" value="${param.scheduleId}">
                <input type="hidden" name="date" value="<%= request.getAttribute("lectureDate") %>">
                <input type="hidden" name="lectureTime" value="<%= request.getAttribute("lectureTime") %>">
                <input type="hidden" name="classId" value="<%= request.getAttribute("classId") %>">
                <input type="hidden" name="divisionId" value="<%= request.getAttribute("divisionId") %>">
                <input type="hidden" name="subjectId" value="<%= request.getAttribute("subjectId") %>">
                <input type="hidden" name="totalPeriods" value="<%= request.getAttribute("totalPeriods") %>">

                <div class="table-responsive">
                    <table class="table table-striped mt-3 align-middle">
                        <thead class="bg-dark text-white">
                            <tr><th>Roll</th><th>Name</th><th>Status</th><th>Attended Periods (Max <%= totalPeriods %>)</th></tr>
                        </thead>
                        <tbody>
                        <% for (Student s : studentList) { %>
                            <tr>
                                <td><%= s.getRollNo() %></td>
                                <td><%= s.getStudentName() %></td>
                               <td>
    <!-- Hidden radios (logic stays SAME) -->
    <input type="radio" name="status_<%= s.getStudentId() %>" value="P"
           id="status_P_<%= s.getStudentId() %>" checked hidden>

    <input type="radio" name="status_<%= s.getStudentId() %>" value="A"
           id="status_A_<%= s.getStudentId() %>" hidden>

    <input type="radio" name="status_<%= s.getStudentId() %>" value="L"
           id="status_L_<%= s.getStudentId() %>" hidden>

    <!-- Single Toggle Button -->
    <button type="button"
            class="btn btn-sm btn-success"
            onclick="togglePA(<%= s.getStudentId() %>)"
            id="toggleBtn_<%= s.getStudentId() %>">
        Present
    </button>
    <button type="button"
        class="btn btn-sm btn-warning ms-2"
        onclick="setLeave(<%= s.getStudentId() %>)"
        id="leaveBtn_<%= s.getStudentId() %>">
    Late
</button>

</td>

                                <td>
                                    <input type="number" name="attendedPeriods_<%= s.getStudentId() %>" class="form-control attended-periods-input" 
                                           min="0" max="<%= totalPeriods %>" value="<%= totalPeriods %>">
                                </td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>

                <div class="text-center mt-4">
<button type="button"
        class="btn btn-success btn-lg"
        data-bs-toggle="modal"
        data-bs-target="#confirmSubmitModal">
    Submit Attendance
</button>



                </div>
            </form>
        </div>
        <% } %>
        <!-- CONFIRM SUBMIT MODAL -->
<div class="modal fade" id="confirmSubmitModal" tabindex="-1">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">

      <div class="modal-header">
        <h5 class="modal-title">Confirm Attendance Submission</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>

      <div class="modal-body">
        <p>
          ⚠️ Are you sure you want to submit attendance?<br>
          <small class="text-muted">Once submitted, changes may not be allowed.</small>
        </p>
      </div>

      <div class="modal-footer">
        <button type="button"
                class="btn btn-secondary"
                data-bs-dismiss="modal">
            Cancel
        </button>

        <button type="button"
                class="btn btn-success"
                onclick="submitAttendanceForm()">
            Yes, Submit
        </button>
      </div>

    </div>
  </div>
</div>

 <!-- TOAST CONTAINER -->
<div class="toast-container position-fixed top-0 end-0 p-3">

    <div id="attendanceToast"
         class="toast align-items-center text-bg-success border-0"
         role="alert"
         aria-live="assertive"
         aria-atomic="true">

        <div class="d-flex">
            <div class="toast-body">
                ✅ Attendance submitted successfully!
            </div>
            <button type="button"
                    class="btn-close btn-close-white me-2 m-auto"
                    data-bs-dismiss="toast"></button>
        </div>

    </div>
</div>

           </div>

<script>
    function updateAttendedPeriods(radioElement) {
        // 1. Get the value of the 'Total Periods' input field.
        const totalPeriodsInput = document.getElementById('totalPeriods');
        const totalPeriods = parseInt(totalPeriodsInput.value, 10);
        
        // 2. Determine the status (P, A, or L)
        const status = radioElement.value;
        let attendedPeriods = 0;

        // 3. Calculate the Attended Periods based on status (Mirroring Server Logic)
        if (status === 'P') {
            attendedPeriods = totalPeriods; // Present = Max Periods
        } else if (status === 'A') {
            attendedPeriods = 0;           // Absent = Zero Periods
        } else if (status === 'L') {
            // Leave = Half Periods (Use Math.floor to handle odd numbers, as periods must be whole)
            attendedPeriods = Math.floor(totalPeriods / 2); 
        }

        // 4. Find the corresponding 'Attended Periods' input field.
        // radioElement.closest('td') finds the parent TD of the radio button
        // .nextElementSibling finds the adjacent TD (which holds the input)
        const periodsCell = radioElement.closest('td').nextElementSibling;
        const periodsInput = periodsCell.querySelector('.attended-periods-input');

        // 5. Update the value of the input field
        periodsInput.value = attendedPeriods;
    }
</script>
<script>
function markAllAttendance(status) {

    // Get total periods from the input
    const totalPeriods = parseInt(
        document.getElementById('totalPeriods').value,
        10
    );

    // Select all radio buttons
    const radios = document.querySelectorAll(
        "input[type='radio'][value='" + status + "']"
    );

    radios.forEach(radio => {
        radio.checked = true;
        updateAttendedPeriods(radio); // reuse existing logic
    });
}
</script>
<script>
function markAll(status) {
    const totalPeriods = document.getElementById('totalPeriods').value;

    document.querySelectorAll('[id^="toggleBtn_"]').forEach(btn => {
        const studentId = btn.id.split('_')[1];

        if (status === 'P') {
            document.getElementById('status_P_' + studentId).checked = true;
            btn.className = 'btn btn-sm btn-success';
            btn.innerText = 'Present';
            setPeriods(studentId, totalPeriods);
        } 
        else if (status === 'A') {
            document.getElementById('status_A_' + studentId).checked = true;
            btn.className = 'btn btn-sm btn-danger';
            btn.innerText = 'Absent';
            setPeriods(studentId, 0);
        }
    });
}
</script>

<script>
function togglePA(studentId) {
    const present = document.getElementById('status_P_' + studentId);
    const absent  = document.getElementById('status_A_' + studentId);
    const btn     = document.getElementById('toggleBtn_' + studentId);
    const totalPeriods = document.getElementById('totalPeriods').value;

    if (present.checked) {
        absent.checked = true;
        btn.classList.remove('btn-success');
        btn.classList.add('btn-danger');
        btn.innerText = 'Absent';
        setPeriods(studentId, 0);
    } else {
        present.checked = true;
        btn.classList.remove('btn-danger');
        btn.classList.add('btn-success');
        btn.innerText = 'Present';
        setPeriods(studentId, totalPeriods);
    }
}

function setLeave(studentId) {
    document.getElementById('status_L_' + studentId).checked = true;

    const totalPeriods = document.getElementById('totalPeriods').value;
    setPeriods(studentId, Math.floor(totalPeriods / 2));

    // reset Present/Absent button UI
    const btn = document.getElementById('toggleBtn_' + studentId);
    btn.classList.remove('btn-success', 'btn-danger');
    btn.classList.add('btn-secondary');
    btn.innerText = 'Leave';
}

function setPeriods(studentId, value) {
    const input = document.querySelector(
        'input[name="attendedPeriods_' + studentId + '"]'
    );
    input.value = value;
}
</script>
<%
Boolean success = (Boolean) session.getAttribute("attendanceSuccess");
if (success != null && success) {
    session.removeAttribute("attendanceSuccess");
%>
<script>
    window.addEventListener("load", function () {
        const toastEl = document.getElementById("attendanceToast");
        const toast = new bootstrap.Toast(toastEl, { delay: 3000 });
        toast.show();
    });
</script>
<%
}
%>
<script>
function submitAttendanceForm() {
    document.querySelector("form[action='SubmitAttendance']").submit();
}
</script>








<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>