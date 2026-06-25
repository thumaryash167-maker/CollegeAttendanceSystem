package com.auth;

import com.db.DBUtil;
import com.dao.StudentAttendanceDAO;
import com.dao.NotificationDAO;
import com.util.EmailUtil;

import java.io.IOException;
import java.sql.*;
import java.util.Enumeration;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SubmitAttendance")
public class SubmitAttendanceServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String dateStr = request.getParameter("date");
        String lectureTime = request.getParameter("lectureTime");

        int classId, divisionId, subjectId, totalPeriods;

        try {
            classId = Integer.parseInt(request.getParameter("classId"));
            divisionId = Integer.parseInt(request.getParameter("divisionId"));
            subjectId = Integer.parseInt(request.getParameter("subjectId"));
            totalPeriods = Integer.parseInt(request.getParameter("totalPeriods"));
        } catch (NumberFormatException e) {
            response.sendRedirect("teacher.jsp?error=InvalidSelection");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("teacherId") == null) {
            response.sendRedirect("login.html?error=SessionExpired");
            return;
        }

        int teacherId = (Integer) session.getAttribute("teacherId");

        String sql =
            "INSERT INTO attendance " +
            "(student_id, class_id, division_id, `date`, lecture_time, subject_id, attended_periods, total_periods, taken_by_teacher_id, status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            java.sql.Date sqlDate = java.sql.Date.valueOf(dateStr);
            java.sql.Time sqlTime = java.sql.Time.valueOf(lectureTime + ":00");

            Enumeration<String> params = request.getParameterNames();
            int batchCount = 0;

            while (params.hasMoreElements()) {
                String param = params.nextElement();

                if (param.startsWith("status_")) {

                    int studentId = Integer.parseInt(param.substring(7));
                    String status = request.getParameter(param);

                    int attended;
                    if ("P".equals(status)) {
                        attended = totalPeriods;
                    } else if ("A".equals(status)) {
                        attended = 0;
                    } else if ("L".equals(status)) {
                        attended = totalPeriods / 2;
                    } else {
                        attended = 0;
                    }

                    ps.setInt(1, studentId);
                    ps.setInt(2, classId);
                    ps.setInt(3, divisionId);
                    ps.setDate(4, sqlDate);
                    ps.setTime(5, sqlTime);
                    ps.setInt(6, subjectId);
                    ps.setInt(7, attended);
                    ps.setInt(8, totalPeriods);
                    ps.setInt(9, teacherId);
                    ps.setString(10, status);

                    ps.addBatch();
                    batchCount++;
                }
            }

            if (batchCount > 0) {

                ps.executeBatch();

                // ⭐ LOW ATTENDANCE NOTIFICATION FEATURE
                StudentAttendanceDAO attDAO = new StudentAttendanceDAO();
                NotificationDAO nDAO = new NotificationDAO();

                Enumeration<String> params2 = request.getParameterNames();

                while (params2.hasMoreElements()) {

                    String param = params2.nextElement();

                    if (param.startsWith("status_")) {

                        int studentId = Integer.parseInt(param.substring(7));

                        int percent = attDAO.getOverallAttendance(studentId);

                        if (percent < 75) {
                            String studentEmail = attDAO.getStudentEmail(studentId);
String parentEmail = attDAO.getParentEmail(studentId);

String subject = "Low Attendance Warning";

String message =
        "Subject: Low Attendance Alert\n\n"
      + "Dear Student / Parent,\n\n"
      + "This is an automated notification from the College ERP System.\n\n"
      + "We would like to inform you that the student's current attendance "
      + "has dropped below the minimum required threshold.\n\n"
      + "-------------------------------------------\n"
      + "Current Attendance : " + percent + "%\n"
      + "Minimum Required   : 75%\n"
      + "Status             : Attendance Risk\n"
      + "-------------------------------------------\n\n"
      + "Kindly ensure regular attendance in upcoming lectures "
      + "to avoid academic issues or examination restrictions.\n\n"
      + "If you have any concerns, please contact the class coordinator "
      + "or college administration.\n\n"
      + "Regards,\n"
      + "Academic Monitoring System\n"
      + "College ERP Portal";

try {

    EmailUtil.sendEmail(studentEmail, subject, message);
    EmailUtil.sendEmail(parentEmail, subject, message);

} catch (Exception e) {
    e.printStackTrace();
}

                            int studentUserId = attDAO.getUserIdByStudentId(studentId);

                            String title = "Low Attendance Warning";
                            String msg = "Your attendance is only " + percent +
                                         "%. Minimum required is 75%.";

                            nDAO.addNotification(studentId, "STUDENT", title, msg);
                        }
                    }
                }

                request.getSession().setAttribute("attendanceSuccess", true);
                response.sendRedirect("TakeAttendance");

            } else {
                response.sendRedirect("TakeAttendance?error=NoAttendanceMarked");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("TeacherDashboard?error=DBError");
        } catch (IllegalArgumentException e) {
            response.sendRedirect("TeacherDashboard?error=InvalidDateOrTime");
        }
    }
}