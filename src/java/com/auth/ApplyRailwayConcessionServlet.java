package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ApplyRailwayConcessionServlet")
public class ApplyRailwayConcessionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");
        int userId = (int) session.getAttribute("userId"); // ✅ IMPORTANT

        String fromStation = request.getParameter("fromStation");
        String toStation = request.getParameter("toStation");
        String duration = request.getParameter("duration");

        if (fromStation == null || toStation == null || duration == null ||
            fromStation.isEmpty() || toStation.isEmpty()) {

            response.sendRedirect("student.jsp?section=services&error=1");
            return;
        }

        try (Connection con = DBUtil.getConnection()) {

            // ✅ Check pending request
            String checkSql =
                "SELECT COUNT(*) FROM railway_concessions WHERE student_id=? AND status='PENDING'";

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, studentId);
                ResultSet rs = ps.executeQuery();
                rs.next();

                if (rs.getInt(1) > 0) {
                    response.sendRedirect("student.jsp?section=services&alreadyApplied=1");
                    return;
                }
            }

            // ✅ Insert concession request
            String insertSql =
                "INSERT INTO railway_concessions (student_id, from_station, to_station, duration, status) " +
                "VALUES (?, ?, ?, ?, 'PENDING')";

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, studentId);
                ps.setString(2, fromStation);
                ps.setString(3, toStation);
                ps.setString(4, duration);
                ps.executeUpdate();
            }

            // 🔔 INSERT NOTIFICATION (CORRECT ID)
            String notifySql =
                "INSERT INTO notifications (user_id, user_role, title, message) " +
                "VALUES (?, 'STUDENT', 'Railway Concession Approved', " +
                "'Your railway concession has been approved. Please collect the physical copy from admin office.')";

            try (PreparedStatement ps = con.prepareStatement(notifySql)) {
                ps.setInt(1, userId);   // ✅ FIXED
                ps.executeUpdate();
            }

            response.sendRedirect("student.jsp?section=services&success=1");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("student.jsp?section=services&dbError=1");
        }
    }
}
