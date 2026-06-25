package com.auth;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.google.gson.JsonObject; // You need to ensure you have a JSON library (like org.json or Gson) in your project

@WebServlet("/DashboardData")
public class DashboardDataServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "thumar"; 

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 1. Authorization check (ensures only logged-in Admin can call this)
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        int studentCount = 0;
        int teacherCount = 0;
        
        Connection con = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            stmt = con.createStatement();

            // 2. Fetch Student Count
            String sqlStudents = "SELECT COUNT(user_id) AS count FROM userss WHERE role = 'STUDENT'";
            rs = stmt.executeQuery(sqlStudents);
            if (rs.next()) {
                studentCount = rs.getInt("count");
            }
            rs.close(); // Close the first result set

            // 3. Fetch Teacher Count
            String sqlTeachers = "SELECT COUNT(user_id) AS count FROM userss WHERE role = 'TEACHER'";
            rs = stmt.executeQuery(sqlTeachers);
            if (rs.next()) {
                teacherCount = rs.getInt("count");
            }

            // 4. Construct JSON response
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("studentCount", studentCount);
            jsonResponse.addProperty("teacherCount", teacherCount);
            jsonResponse.addProperty("success", true);
            out.print(jsonResponse.toString());

        } catch (Exception e) {
            e.printStackTrace();
            // Send JSON error response
            JsonObject jsonError = new JsonObject();
            jsonError.addProperty("success", false);
            jsonError.addProperty("message", "Database error fetching counts: " + e.getMessage());
            out.print(jsonError.toString());

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            
        } finally {
            // Close resources
            try { if (rs != null) rs.close(); } catch (SQLException e) { /* ignored */ }
            try { if (stmt != null) stmt.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}