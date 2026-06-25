package com.assignments;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewSubmissions")
public class ViewSubmissionsServlet extends HttpServlet {

    public static class AssignmentSummary {
        public int assignmentId;
        public String title;
        public String description;
        public Date dueDate;
        public String subjectName;
        public int totalSubmissions;
        public int totalStudents; 
        public int lateSubmissions;


        public AssignmentSummary(int id, String title, String desc, Date date, String subject, int subCount, int totalStudents, int lateSubs) {
            this.assignmentId = id;
            this.title = title;
            this.description = desc;
            this.dueDate = date;
            this.subjectName = subject;
            this.totalSubmissions = subCount;
            this.totalStudents = totalStudents;
            this.lateSubmissions = lateSubs;
        }
    }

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
        
        // SQL: List assignments, count submissions, and count total students in that class/division
        String sql = "SELECT a.assignment_id, a.title, a.description, a.due_date, sub.subject_name, " +
             "COUNT(s.submission_id) AS total_submissions, " +
             "SUM(CASE WHEN s.submitted_on IS NOT NULL AND DATE(s.submitted_on) > a.due_date THEN 1 ELSE 0 END) AS late_submissions, " +
             "(SELECT COUNT(student_id) FROM students WHERE class_id = a.class_id AND division_id = a.division_id) AS total_students_in_class " +
             "FROM assignments a " +
             "LEFT JOIN subjects sub ON a.subject_id = sub.subject_id " +
             "LEFT JOIN submissions s ON a.assignment_id = s.assignment_id " +
             "WHERE a.uploaded_by_teacher_id = ? " +
             "GROUP BY a.assignment_id, a.title, a.description, a.due_date, sub.subject_name " +
             "ORDER BY a.due_date DESC";


        try {
            con = DBUtil.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, teacherId);
                
                try (ResultSet rs = ps.executeQuery()) {
                    List<AssignmentSummary> assignmentData = new ArrayList<>();
                    while (rs.next()) {
                        assignmentData.add(new AssignmentSummary(
                            rs.getInt("assignment_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getDate("due_date"),
                            rs.getString("subject_name"),
                            rs.getInt("total_submissions"),
                            rs.getInt("total_students_in_class"),
                            rs.getInt("late_submissions")
                        ));
                    }
                    
                    request.setAttribute("assignmentData", assignmentData);
                    request.getRequestDispatcher("/submissionSummary.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=SubmissionDBErrorSummary");
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }
}