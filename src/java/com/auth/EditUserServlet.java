package com.auth;

import com.model.User;
import java.io.IOException;
import java.sql.*;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditUser")
public class EditUserServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "thumar"; 

    // --- A. Handle GET Request (Fetch existing data) ---
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        String userIdStr = request.getParameter("id");
        int userId = 0;
        try {
            userId = Integer.parseInt(userIdStr);
        } catch (NumberFormatException e) {
            response.sendRedirect("ViewUsers?error=Invalid User ID specified.");
            return;
        }

        User user = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            
            // Query to fetch the single user record
            String sql = "SELECT user_id, full_name, email, username, role, status FROM userss WHERE user_id = ?";
            ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();

            if (rs.next()) {
                user = new User(
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("status")
                );
            }

            if (user != null) {
                // Pass the User object to the JSP
                request.setAttribute("userToEdit", user);
                RequestDispatcher dispatcher = request.getRequestDispatcher("editUser.jsp");
                dispatcher.forward(request, response);
            } else {
                response.sendRedirect("ViewUsers?error=User not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ViewUsers?error=Database error while fetching user data.");
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { /* ignored */ }
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }

    // --- B. Handle POST Request (Save updated data) ---
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        // 1. Get ALL parameters from the form (including the hidden ID)
        String userIdStr = request.getParameter("userId");
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String role = request.getParameter("role");
        String status = request.getParameter("status");
        
        int userId = Integer.parseInt(userIdStr);

        Connection con = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            // 2. SQL Query: UPDATE the user record
            String sql = "UPDATE userss SET full_name=?, email=?, username=?, role=?, status=? WHERE user_id=?";
            ps = con.prepareStatement(sql);

            // 3. Set the parameters
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, username);
            ps.setString(4, role.toUpperCase()); // Ensure role is uppercase
            ps.setString(5, status.toUpperCase()); // Ensure status is uppercase
            ps.setInt(6, userId); // Use userId in the WHERE clause

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                response.sendRedirect("ViewUsers?message=User " + username + " updated successfully!");
            } else {
                response.sendRedirect("ViewUsers?error=Update failed. User ID " + userId + " not found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ViewUsers?error=Database error during update: " + e.getMessage());
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}