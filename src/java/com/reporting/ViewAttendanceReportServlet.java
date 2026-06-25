package com.reporting;

import com.db.DBUtil; // Assuming your DB utility class is in com.db.DBUtil
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewAttendanceReport")
public class ViewAttendanceReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Integer teacherIdObj = (session != null) ? (Integer) session.getAttribute("teacherId") : null;

        // Security check
        if (teacherIdObj == null || teacherIdObj == 0) {
            response.sendRedirect("login.html?error=SessionExpired"); 
            return;
        }

        int teacherId = teacherIdObj;
        Connection con = null;
        
        // --- CORRECTED SQL Query for Attendance Summary ---
        // 🔑 FIX: Replaced 'is_present = 1' with 'status = 'P'' (Present)
        String sql = "SELECT s.roll_no, s.student_name, c.class_name, d.division_name, sub.subject_name, " +
                     "   SUM(CASE WHEN a.status = 'P' THEN 1 ELSE 0 END) AS total_attended, " + // Counts Present records
                     "   COUNT(a.attendance_id) AS total_lectures " + // Counts all records for the group
                     "FROM students s " +
                     "JOIN classes c ON s.class_id = c.class_id " +
                     "JOIN divisions d ON s.division_id = d.division_id " +
                     "JOIN attendance a ON s.student_id = a.student_id " +
                     "JOIN subjects sub ON a.subject_id = sub.subject_id " +
                     "WHERE a.taken_by_teacher_id = ? " +
                     "GROUP BY s.student_id, c.class_name, d.division_name, sub.subject_name " +
                     "ORDER BY s.roll_no, sub.subject_name";

        try {
            con = DBUtil.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                
                ps.setInt(1, teacherId); // Set the teacherId filter
                
                try (ResultSet rs = ps.executeQuery()) {
                    List<ReportRow> reportData = new ArrayList<>();
                    while (rs.next()) {
                        int totalAttended = rs.getInt("total_attended");
                        int totalLectures = rs.getInt("total_lectures");
                        
                        double percentage = (totalLectures > 0) ? 
                            (double) totalAttended / totalLectures * 100 : 0.0;

                        reportData.add(new ReportRow(
                            rs.getString("roll_no"),
                            rs.getString("student_name"),
                            rs.getString("class_name") + " " + rs.getString("division_name"),
                            rs.getString("subject_name"),
                            totalAttended,
                            totalLectures,
                            percentage
                        ));
                    }
                    
                    request.setAttribute("reportData", reportData);
                    request.getRequestDispatcher("/attendanceReport.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            // Redirect with a new error tag if this version fails
            response.sendRedirect("TeacherDashboard?error=ReportDBError:SQL_Failed_StatusCheck");
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }
    
    /**
     * Inner class to structure and hold the report data for the JSP. (No change here)
     */
    public static class ReportRow {
        public String rollNo;
        public String studentName;
        public String className;
        public String subjectName;
        public int attended;
        public int total;
        public double percentage;

        public ReportRow(String rollNo, String studentName, String className, String subjectName, int attended, int total, double percentage) {
            this.rollNo = rollNo;
            this.studentName = studentName;
            this.className = className;
            this.subjectName = subjectName;
            this.attended = attended;
            this.total = total;
            this.percentage = percentage;
        }
    }
}