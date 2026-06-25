package com.assignments;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewIndividualSubmissions")
public class ViewIndividualSubmissionsServlet extends HttpServlet {
    
    public static class SubmissionDetail {
        public int submissionId;
        public String studentName;
        public String rollNo;
        public String filename;
        public String submissionPath; 
        public Timestamp submittedOn;
        // Add grade, feedback columns as needed
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 1. Get assignment ID from URL parameter
        String assignmentIdStr = request.getParameter("assignmentId");
        if (assignmentIdStr == null || assignmentIdStr.isEmpty()) { 
            response.sendRedirect("ViewSubmissions?error=MissingAssignmentID");
            return;
        }
        int assignmentId = Integer.parseInt(assignmentIdStr);
        
        // 2. SQL to fetch submission details and student info
        String sql = "SELECT sub.submission_id, sub.submission_filename, sub.submission_path, sub.submitted_on, " +
                     "       s.student_name, s.roll_no " +
                     "FROM submissions sub " +
                     "JOIN students s ON sub.student_id = s.student_id " +
                     "WHERE sub.assignment_id = ?";
        
        Connection con = null;
        try {
            con = DBUtil.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, assignmentId);
                
                try (ResultSet rs = ps.executeQuery()) {
                    List<SubmissionDetail> details = new ArrayList<>();
                    while (rs.next()) {
                        SubmissionDetail detail = new SubmissionDetail();
                        detail.submissionId = rs.getInt("submission_id");
                        detail.studentName = rs.getString("student_name");
                        detail.rollNo = rs.getString("roll_no");
                        detail.filename = rs.getString("submission_filename");
                        detail.submissionPath = rs.getString("submission_path"); 
                        detail.submittedOn = rs.getTimestamp("submitted_on");
                        details.add(detail);
                    }
                    request.setAttribute("submissionDetails", details);
                    request.setAttribute("assignmentId", assignmentId);
                    request.getRequestDispatcher("/submissionDetail.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) { 
            e.printStackTrace(); 
            response.sendRedirect("ViewSubmissions?error=SubmissionDBErrorDetail");
        }
        finally {
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }
}