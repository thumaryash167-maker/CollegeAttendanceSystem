package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditStudentProfile")
public class EditStudentProfileServlet extends HttpServlet {

    // 🔹 LOAD EXISTING DATA INTO FORM
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer studentIdObj = (session != null) ? (Integer) session.getAttribute("studentId") : null;

        if (studentIdObj == null || studentIdObj == 0) {
            response.sendRedirect("login.jsp?error=SessionExpired");
            return;
        }

        String sql =
                "SELECT u.user_id, u.username, u.full_name, s.roll_no, s.email " +
                "FROM students s " +
                "JOIN userss u ON s.user_id = u.user_id " +
                "WHERE s.student_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentIdObj);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    request.setAttribute("studentId", studentIdObj);
                    request.setAttribute("userId", rs.getInt("user_id"));
                    request.setAttribute("username", rs.getString("username"));
                    request.setAttribute("fullName", rs.getString("full_name"));
                    request.setAttribute("email", rs.getString("email"));
                    request.setAttribute("rollNo", rs.getString("roll_no"));

                    request.getRequestDispatcher("/editStudentProfile.jsp")
                           .forward(request, response);
                    return;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        response.sendRedirect("student.jsp?error=ProfileNotFound");
    }

    // 🔹 SAVE UPDATED PROFILE
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int studentId = Integer.parseInt(request.getParameter("studentId"));
        int userId = Integer.parseInt(request.getParameter("userId"));
        String newFullName = request.getParameter("fullName");
        String newEmail = request.getParameter("email");
        String newUsername = request.getParameter("username");
        String newPassword = request.getParameter("password");

        boolean success = false;

        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);

            // 🔹 UPDATE USERS TABLE
            String userSql =
                    "UPDATE userss SET full_name=?, username=? WHERE user_id=?";
            try (PreparedStatement ps = con.prepareStatement(userSql)) {
                ps.setString(1, newFullName);
                ps.setString(2, newUsername);
                ps.setInt(3, userId);
                ps.executeUpdate();
            }

            // 🔹 UPDATE PASSWORD (OPTIONAL)
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                String passSql = "UPDATE userss SET password=? WHERE user_id=?";
                try (PreparedStatement ps = con.prepareStatement(passSql)) {
                    ps.setString(1, newPassword);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
            }

            // 🔹 UPDATE STUDENTS TABLE
            String studentSql =
                    "UPDATE students SET student_name=?, email=? WHERE student_id=?";
            try (PreparedStatement ps = con.prepareStatement(studentSql)) {
                ps.setString(1, newFullName);
                ps.setString(2, newEmail);
                ps.setInt(3, studentId);
                ps.executeUpdate();
            }

            con.commit();
            success = true;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (success) {
            response.sendRedirect("ViewStudentProfile?message=success");
        } else {
            response.sendRedirect("ViewStudentProfile?message=error");
        }
    }
}
