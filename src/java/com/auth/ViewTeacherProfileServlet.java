package com.auth;

import com.db.DBUtil; // Assuming this class provides DB connection
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewTeacherProfile")
public class ViewTeacherProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer teacherIdObj = (session != null) ? (Integer) session.getAttribute("teacherId") : null;
        
        if (teacherIdObj == null || teacherIdObj == 0) {
            response.sendRedirect("login.html?error=SessionExpired");
            return;
        }

        int teacherId = teacherIdObj;
        Connection con = null;

        // *** MODIFIED: REMOVED subject_id FROM SELECT ***
        String sql = "SELECT " +
                     "u.username, u.full_name, u.email AS user_email, u.role, " +
                     "t.teacher_name, t.email AS teacher_email " +
                     "FROM teachers t " +
                     "JOIN userss u ON t.user_id = u.user_id " +
                     "WHERE t.teacher_id = ?";

        try {
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/ty_attendance_system", "root", "thumar");
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, teacherId);
                
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        // Store retrieved data as request attributes
                        request.setAttribute("username", rs.getString("username"));
                        request.setAttribute("fullName", rs.getString("full_name"));
                        request.setAttribute("teacherName", rs.getString("teacher_name"));
                        request.setAttribute("email", rs.getString("teacher_email"));
                        // Removed request.setAttribute("subjectId", ...)
                        request.setAttribute("teacherId", teacherId); 
                        
                        request.getRequestDispatcher("/teacherProfile.jsp").forward(request, response);
                    } else {
                        response.sendRedirect("teacher.jsp?error=ProfileNotFound");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=DatabaseErrorProfile");
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }
}