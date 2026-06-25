package com.auth;

import com.db.DBUtil; // Assuming your DB utility class is in com.db.DBUtil
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditTeacherProfile")
public class EditTeacherProfileServlet extends HttpServlet {

    // Helper method to fetch and display current data for the form
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer teacherIdObj = (session != null) ? (Integer) session.getAttribute("teacherId") : null;
        
        if (teacherIdObj == null || teacherIdObj == 0) {
            response.sendRedirect("login.html?error=SessionExpired");
            return;
        }

        Connection con = null;
        // Query to get ALL necessary data for the form
        String sql = "SELECT u.user_id, u.username, u.full_name, t.email " +
                     "FROM teachers t " +
                     "JOIN userss u ON t.user_id = u.user_id " +
                     "WHERE t.teacher_id = ?";

        try {
            con = DBUtil.getConnection(); 
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, teacherIdObj);
                
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        // Set attributes needed to pre-fill the form fields
                        request.setAttribute("teacherId", teacherIdObj);
                        request.setAttribute("userId", rs.getInt("user_id"));
                        request.setAttribute("username", rs.getString("username"));
                        request.setAttribute("fullName", rs.getString("full_name"));
                        request.setAttribute("email", rs.getString("email"));
                        
                        // Forward to the JSP form
                        request.getRequestDispatcher("/editTeacherProfile.jsp").forward(request, response);
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=DatabaseErrorProfileLoad");
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
        response.sendRedirect("teacher.jsp?error=ProfileNotFound");
    }

    // Handles the form submission (saving changes)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Get IDs and parameters
        int teacherId = Integer.parseInt(request.getParameter("teacherId"));
        int userId = Integer.parseInt(request.getParameter("userId"));
        String newFullName = request.getParameter("fullName");
        String newEmail = request.getParameter("email");
        String newUsername = request.getParameter("username");
        String newPassword = request.getParameter("password"); // Optional password

        Connection con = null;
        PreparedStatement psUser = null;
        PreparedStatement psTeacher = null;
        boolean updateSuccess = false;

        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false); // Start transaction for multi-table update

            // 2. UPDATE userss table
            // Update Full Name and Username
            String userUpdateSql = "UPDATE userss SET full_name=?, username=? WHERE user_id=?";
            psUser = con.prepareStatement(userUpdateSql);
            psUser.setString(1, newFullName);
            psUser.setString(2, newUsername);
            psUser.setInt(3, userId);
            psUser.executeUpdate();
            
            // Update Password (only if provided)
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                String passwordUpdateSql = "UPDATE userss SET password=? WHERE user_id=?";
                try (PreparedStatement psPass = con.prepareStatement(passwordUpdateSql)) {
                    psPass.setString(1, newPassword); 
                    psPass.setInt(2, userId);
                    psPass.executeUpdate();
                }
            }

            // 3. UPDATE teachers table
            // Update Teacher Name and Email
            String teacherUpdateSql = "UPDATE teachers SET teacher_name=?, email=? WHERE teacher_id=?";
            psTeacher = con.prepareStatement(teacherUpdateSql);
            psTeacher.setString(1, newFullName); // Assuming teacher_name matches full_name
            psTeacher.setString(2, newEmail);
            psTeacher.setInt(3, teacherId);
            psTeacher.executeUpdate();

            // 4. Commit changes
            con.commit();
            updateSuccess = true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (SQLException ex) {} // Rollback on failure
        } finally {
            // Close resources
            try { if (psTeacher != null) psTeacher.close(); } catch (SQLException e) {}
            try { if (psUser != null) psUser.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }

        // 5. Redirect based on result
        if (updateSuccess) {
            // Redirect back to the profile page with a success message
            response.sendRedirect("ViewTeacherProfile?message=success");
        } else {
            // Redirect to the edit form with an error message
            response.sendRedirect("ViewTeacherProfile?message=error");
        }
    }
}