package com.auth;

import com.model.User;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.sql.SQLException;


@WebServlet("/ViewUsers")
public class ViewUsersServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "thumar"; 

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authorization Check (for security)
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        List<User> userList = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);

            // 2. Fetch all necessary user columns
            String sql = "SELECT user_id, full_name, email, username, role, status FROM userss ORDER BY user_id DESC";
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            // 3. Populate the list of User objects
            while (rs.next()) {
                User user = new User(
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("status")
                );
                userList.add(user);
            }

            // 4. Set the list as a request attribute
            request.setAttribute("users", userList);
            
            // 5. Forward to the JSP page for display
            RequestDispatcher dispatcher = request.getRequestDispatcher("viewUsers.jsp");
            dispatcher.forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Failed to retrieve user data: " + e.getMessage());
            RequestDispatcher dispatcher = request.getRequestDispatcher("admin.jsp"); 
            dispatcher.forward(request, response);
        } finally {
            // Close resources
            try { if (rs != null) rs.close(); } catch (SQLException e) { /* ignored */ }
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}