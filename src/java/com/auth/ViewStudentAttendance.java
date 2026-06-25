package com.auth;

import com.dao.StudentAttendanceDAO;
import com.dao.NotificationDAO;
import com.dao.ParentDAO;
import com.util.LowAttendanceMailUtil;

import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewStudentAttendance")
public class ViewStudentAttendance extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // 🔐 SESSION VALIDATION (NO CHANGE)
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        // 🔹 IDs FROM SESSION
        int studentId = Integer.parseInt(session.getAttribute("studentId").toString());
        int userId = Integer.parseInt(session.getAttribute("userId").toString()); // ✅ REQUIRED FOR NOTIFICATIONS

        // 🔹 DAO OBJECTS
        StudentAttendanceDAO attendanceDAO = new StudentAttendanceDAO();
        NotificationDAO notificationDAO = new NotificationDAO();

        // 🔹 MONTHLY ATTENDANCE
        Map<String, Integer> monthlyAttendanceData =
                attendanceDAO.getMonthlyAttendance(studentId);

        // 🔹 OVERALL ATTENDANCE
        int overallAttendance =
                attendanceDAO.getOverallAttendance(studentId);

        System.out.println("OVERALL ATTENDANCE = " + overallAttendance);

        // 🔔 LOW ATTENDANCE ALERT (STUDENT + PARENT)
        if (overallAttendance < 75) {

            boolean alreadySent =
                    notificationDAO.isNotificationAlreadySent(
                            userId,                 // ✅ FIXED (was studentId)
                            "STUDENT",
                            "Low Attendance Alert"
                    );

            if (!alreadySent) {

                // 🔔 STUDENT NOTIFICATION (WEB)
                notificationDAO.addNotification(
                        userId,                  // ✅ FIXED (was studentId)
                        "STUDENT",
                        "Low Attendance Alert",
                        "⚠ Your overall attendance is below 75%. Please attend classes regularly."
                );

                // 🔔 PARENT NOTIFICATION (WEB)
                int parentId = attendanceDAO.getParentIdByStudent(studentId);

                if (parentId > 0) {

                    ParentDAO parentDAO = new ParentDAO();
                    int parentUserId = parentDAO.getUserIdByParentId(parentId);

                    if (parentUserId > 0) {
                        notificationDAO.addNotification(
                                parentUserId,
                                "PARENT",
                                "Low Attendance Alert",
                                "Your child's attendance is below 75%. Kindly ensure regular attendance."
                        );
                    }
                }

                // 📧 PARENT EMAIL (ADD-ON, NO LOGIC CHANGE)
                LowAttendanceMailUtil.sendParentLowAttendanceMail(
                        studentId,
                        session.getAttribute("studentName").toString(),
                        overallAttendance
                );
            }
        }

        // 🔔 NOTIFICATION COUNT (NO CHANGE)
        int unreadNotifications =
                notificationDAO.getUnreadCount(userId, "STUDENT");

        request.setAttribute("notificationCount", unreadNotifications);

        // 🔹 READ SECTION PARAMETER (NO CHANGE)
        String section = request.getParameter("section");
        if (section == null || section.trim().isEmpty()) {
            section = "attendance";
        }

        // 🔹 SET JSP ATTRIBUTES
        request.setAttribute("monthlyAttendanceData", monthlyAttendanceData);
        request.setAttribute("overallAttendance", overallAttendance);
        request.setAttribute("section", "attendance");

        // 🔹 FORWARD TO STUDENT DASHBOARD
        request.getRequestDispatcher("student.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
