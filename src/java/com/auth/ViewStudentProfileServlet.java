package com.auth;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewStudentProfile")
public class ViewStudentProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer studentIdObj =
                (session != null) ? (Integer) session.getAttribute("studentId") : null;

        if (studentIdObj == null || studentIdObj == 0) {
            response.sendRedirect("login.html?error=SessionExpired");
            return;
        }

        int studentId = studentIdObj;

        String sql =
            "SELECT u.username, u.full_name, u.email, " +
            "s.student_name, s.roll_no " +
            "FROM students s " +
            "JOIN userss u ON s.user_id = u.user_id " +
            "WHERE s.student_id = ?";

        try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ty_attendance_system",
                    "root",
                    "thumar");
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                // ✅ SEND DATA FOR studentProfile.jsp
                request.setAttribute("studentId", studentId);
                request.setAttribute("studentName", rs.getString("student_name"));
                request.setAttribute("rollNo", rs.getString("roll_no"));
                request.setAttribute("email", rs.getString("email"));
                request.setAttribute("username", rs.getString("username"));

                // ✅ FORWARD TO PROFILE JSP (NOT student.jsp)
                request.getRequestDispatcher("studentProfile.jsp")
                       .forward(request, response);
            } else {
                response.sendRedirect("student.jsp?error=ProfileNotFound");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("student.jsp?error=DatabaseErrorProfile");
        }
    }
}