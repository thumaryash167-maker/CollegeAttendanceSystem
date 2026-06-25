package com.auth;

import com.dao.StudentAttendanceDAO;
import com.dao.AssignmentDAO;
import com.dao.NotificationDAO;
import com.db.DBUtil;
import com.model.Notification;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.Map;

@WebServlet("/ViewStudentDashboard")
public class ViewStudentDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        int classId = (int) session.getAttribute("classId");
        int divisionId = (int) session.getAttribute("divisionId");
        int userId = (int) session.getAttribute("userId");

        // 🔹 DAOs
        StudentAttendanceDAO attendanceDAO = new StudentAttendanceDAO();
        AssignmentDAO assignmentDAO = new AssignmentDAO();
        NotificationDAO notificationDAO = new NotificationDAO();

        // 🔹 EXISTING DATA (UNCHANGED)
        int overallAttendance = attendanceDAO.getOverallAttendance(studentId);
        Integer studentUserIdObj = (Integer) session.getAttribute("userId");
String studentName = (String) session.getAttribute("studentName");

if (studentUserIdObj != null && studentName != null) {

    int studentUserId = studentUserIdObj;

    com.service.LowAttendanceService.processLowAttendance(
            studentId,
            studentUserId,
            studentName,
            overallAttendance
    );
}

        Map<String, Integer> monthlyAttendanceData =
                attendanceDAO.getMonthlyAttendance(studentId);
        // ⭐ MONTHLY ATTENDANCE REPORT MAIL
StringBuilder report = new StringBuilder();

report.append("Dear Student,\n\n");
report.append("This is your Monthly Attendance Performance Report.\n\n");

report.append("Month Wise Attendance:\n");

for(String month : monthlyAttendanceData.keySet()){
    report.append("• Month ")
          .append(month)
          .append(" : ")
          .append(monthlyAttendanceData.get(month))
          .append("%\n");
}

report.append("\nOverall Attendance : ")
      .append(overallAttendance)
      .append("%\n\n");

report.append("Kindly maintain minimum 75% attendance "
        + "to remain eligible for examinations.\n\n");

report.append("Regards,\nAcademic Monitoring System\nCollege ERP Portal");

try {
    com.dao.StudentDAO sdao = new com.dao.StudentDAO();
    String email = sdao.getStudentEmail(studentId);

    com.util.EmailUtil.sendEmail(
            email,
            "Monthly Attendance Report",
            report.toString()
    );

    System.out.println("Monthly attendance mail sent");

} catch (Exception e) {
    e.printStackTrace();
}

        int pendingAssignments =
                assignmentDAO.getPendingAssignmentCount(studentId, classId, divisionId);

        int unreadNotifications =
                notificationDAO.getUnreadCount(userId, "STUDENT");

        // ==================================================
        // ✅ NEW FEATURE 1: ATTENDANCE RISK
        // ==================================================
        String attendanceRisk = (overallAttendance < 75) ? "LOW" : "SAFE";

        // ==================================================
        // ✅ NEW FEATURE 2: NEXT ASSIGNMENT DUE
        // ==================================================
        String nextAssignmentTitle = null;
        Date nextAssignmentDate = null;

        try (Connection con = DBUtil.getConnection()) {

            String sql =
                "SELECT title, due_date FROM assignments " +
                "WHERE class_id=? AND division_id=? AND due_date >= CURDATE() " +
                "ORDER BY due_date ASC LIMIT 1";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, classId);
            ps.setInt(2, divisionId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nextAssignmentTitle = rs.getString("title");
                nextAssignmentDate = rs.getDate("due_date");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ==================================================
        // ✅ NEW FEATURE 3: LATEST NOTIFICATION PREVIEW
        // ==================================================
        Notification latestNotification =
                notificationDAO.getLatestNotification(userId, "STUDENT");

        // ==================================================
        // 🔹 SET ALL ATTRIBUTES
        // ==================================================
        request.setAttribute("overallAttendance", overallAttendance);
        request.setAttribute("monthlyAttendanceData", monthlyAttendanceData);
        request.setAttribute("pendingAssignments", pendingAssignments);
        request.setAttribute("notificationCount", unreadNotifications);

        // NEW
        request.setAttribute("attendanceRisk", attendanceRisk);
        request.setAttribute("nextAssignmentTitle", nextAssignmentTitle);
        request.setAttribute("nextAssignmentDate", nextAssignmentDate);
        request.setAttribute("latestNotification", latestNotification);

        // Sidebar highlight
        String section = request.getParameter("section");
        if (section == null) section = "dashboard";
        request.setAttribute("section", section);

        // 🔹 FORWARD
        request.getRequestDispatcher("student.jsp")
               .forward(request, response);
    }
}
