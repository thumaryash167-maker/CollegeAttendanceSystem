package com.auth;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddUser")
public class AddUserServlet extends HttpServlet {

    // Database connection constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "thumar"; 

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Get parameters from the addUser.jsp form
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");     // Fetched from the dropdown
        String status = request.getParameter("status"); // Fetched from the dropdown

        Connection con = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            // 2. SQL Query to insert the new user
            // Note: 'created_at' column is typically handled automatically by the database (timestamp)
            String sql = "INSERT INTO userss(full_name, email, username, password, role, status) VALUES(?,?,?,?,?,?)";
            ps = con.prepareStatement(sql);

            // 3. Set the parameters
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, username);
            ps.setString(4, password); // Reminder: Should be hashed for security!
            ps.setString(5, role);
            ps.setString(6, status);

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                // Success: Redirect to a view page (which we'll build next)
                response.sendRedirect("admin.jsp?message=User added successfully!&tab=users");
            } else {
                // Failure: Redirect back to the add user form with an error
                response.sendRedirect("addUser.jsp?error=Failed to add user.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            // In a real app, check for unique constraint violations (e.g., duplicate username)
            response.sendRedirect("addUser.jsp?error=Database error: " + e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("addUser.jsp?error=System error occurred.");
        } finally {
            // 4. Close resources
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}