package com.auth;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteUser")
public class DeleteUserServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "thumar"; 

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authorization Check (for security)
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        // 2. Get the User ID parameter
        String userIdStr = request.getParameter("userId");
        int userId = -1;
        if (userIdStr != null) {
            try {
                userId = Integer.parseInt(userIdStr);
            } catch (NumberFormatException e) {
                // Handle invalid ID format
                response.sendRedirect("ViewUsers?error=Invalid user ID format.");
                return;
            }
        }

        Connection con = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            // 3. SQL Query: DELETE a user based on user_id
            String sql = "DELETE FROM userss WHERE user_id = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, userId);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                // Success: Redirect back to the user list with a success message
                response.sendRedirect("ViewUsers?message=User ID " + userId + " deleted successfully.");
            } else {
                // Failure: User ID not found
                response.sendRedirect("ViewUsers?error=User ID " + userId + " not found or deletion failed.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            // Handle database constraint errors (e.g., foreign key violation)
            String errorMsg = "Deletion failed due to database error. Check if user is linked to other records (e.g., attendance).";
            response.sendRedirect("ViewUsers?error=" + errorMsg);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ViewUsers?error=System error occurred.");
        } finally {
            // 4. Close resources
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}