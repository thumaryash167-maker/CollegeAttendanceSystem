package com.auth;

import com.model.Student; // Ensure you have this Student class model
import com.db.DBUtil; // Replace with your actual database utility class if necessary
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/GetStudentList")
public class GetStudentListServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || !"TEACHER".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.html");
            return;
        }

        String date = request.getParameter("lectureDate");
        int classId = 0;
        int subjectId = 0;
        int totalPeriods = 0;
        int divisionId = 0;
        
        try {
            // 1. READ PARAMETERS (Required to filter students)
            classId = Integer.parseInt(request.getParameter("classId")); 
            subjectId = Integer.parseInt(request.getParameter("subjectId"));
            totalPeriods = Integer.parseInt(request.getParameter("totalPeriods"));
            divisionId = Integer.parseInt(request.getParameter("divisionId")); 

        } catch (NumberFormatException e) {
             response.sendRedirect("teacher.jsp?error=Invalid selection. Please ensure all fields are selected.");
             return;
        }
        
        List<Student> studentList = new ArrayList<>(); 
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // NOTE: Replace DBUtil.getConnection() with your direct DriverManager connection if you don't use a utility class
            // con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD); 
            con = DBUtil.getConnection(); 

            // 2. USE JOIN AND WHERE CLAUSE TO FILTER STUDENTS
            // This query matches the correct table structure: userss and student_class_map
            String sql = "SELECT u.user_id, u.full_name, u.username " +
                         "FROM userss u " + 
                         "JOIN student_class_map scm ON u.user_id = scm.student_id " +
                         "WHERE u.role = 'STUDENT' AND scm.class_id = ? AND scm.division_id = ? " + 
                         "ORDER BY u.username ASC"; // u.username often serves as Roll No.
                         
            ps = con.prepareStatement(sql);
            ps.setInt(1, classId); 
            ps.setInt(2, divisionId); 
            rs = ps.executeQuery();
            
            while (rs.next()) {
                // The Student model must use user_id, full_name, and username
               Student student = new Student(
               rs.getInt("user_id"),        // studentId
               rs.getString("full_name"),   // studentName
               rs.getString("username"),    // rollNo
               ""                           // email (empty if not needed)
               );

                studentList.add(student);
            }
            
            if (studentList.isEmpty()) {
                 throw new SQLException("No students found for Class ID " + classId + " and Division ID " + divisionId + ".");
            }

            // 3. FORWARD TO JSP (Instead of printing JSON)
            request.setAttribute("studentList", studentList);
            request.setAttribute("date", date);
            request.setAttribute("classId", classId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("totalPeriods", totalPeriods);
            
            RequestDispatcher dispatcher = request.getRequestDispatcher("markAttendance.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            String errorMsg = e.getMessage().contains("No students found") 
                            ? "Data Error: No students are mapped to the selected Class/Division combination in the database."
                            : "Database Error: Failed to load students. Check the student_class_map table setup.";
            response.sendRedirect("teacher.jsp?error=" + errorMsg);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=System Error during student list retrieval: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) { /* ignored */ }
            try { if (ps != null) ps.close(); } catch (SQLException e) { /* ignored */ }
            try { if (con != null) con.close(); } catch (SQLException e) { /* ignored */ }
        }
    }
}