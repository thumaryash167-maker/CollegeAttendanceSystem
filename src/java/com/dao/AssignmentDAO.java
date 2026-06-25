package com.dao;

import com.model.StudentAssignmentView;
import com.db.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {

    /**
     * Fetch assignments for a student with submission status.
     */
    public List<StudentAssignmentView> getAssignmentsForStudent(int studentId, int classId, int divisionId)
            throws SQLException {

        List<StudentAssignmentView> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        // Use the correct column name for submissions: submission_path (not file_path)
        String sql =
    "SELECT A.assignment_id, A.title, S.subject_name, A.due_date, " +
    "A.file_path AS teacher_file_path, " +
    "Sub.submission_path AS submission_file_path, Sub.status, Sub.grade, " +
    "CASE " +
    "  WHEN Sub.submitted_on IS NOT NULL " +
    "   AND DATE(Sub.submitted_on) > A.due_date " +
    "  THEN 1 ELSE 0 " +
    "END AS is_late " +
    "FROM assignments A " +
    "JOIN subjects S ON A.subject_id = S.subject_id " +
    "LEFT JOIN submissions Sub ON A.assignment_id = Sub.assignment_id AND Sub.student_id = ? " +
    "WHERE A.class_id = ? AND A.division_id = ? " +
    "ORDER BY A.due_date DESC";


        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);

            ps.setInt(1, studentId);
            ps.setInt(2, classId);
            ps.setInt(3, divisionId);

            rs = ps.executeQuery();

            while (rs.next()) {
                StudentAssignmentView obj = new StudentAssignmentView(
                    rs.getInt("assignment_id"),
                    rs.getString("title"),
                    rs.getString("subject_name"),
                    rs.getString("due_date")
                        
                );

                obj.setTeacherFilePath(rs.getString("teacher_file_path"));
                obj.setSubmissionFilePath(rs.getString("submission_file_path"));

                String status = rs.getString("status");
                obj.setStatus(status == null ? "Pending" : status);

                obj.setGrade(rs.getString("grade"));
                obj.setLate(rs.getInt("is_late") == 1);


                list.add(obj);
            }

        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException ignored) {}
            if (ps != null) try { ps.close(); } catch (SQLException ignored) {}
            if (conn != null) try { conn.close(); } catch (SQLException ignored) {}
        }

        return list;
    }

    /**
     * Save or update assignment submission.
     */
    public void saveSubmission(int assignmentId, int studentId, String filePath, String notes)
            throws SQLException {

        String sql =
            "INSERT INTO submissions (assignment_id, student_id, submission_filename, submission_path, status, submitted_on) " +
            "VALUES (?, ?, ?, ?, 'SUBMITTED', NOW()) " +
            "ON DUPLICATE KEY UPDATE submission_filename=?, submission_path=?, status='SUBMITTED', submitted_on=NOW()";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ps.setInt(2, studentId);
            ps.setString(3, filePath == null ? null : filePath); // filename
            ps.setString(4, filePath); // path
            ps.setString(5, filePath);
            ps.setString(6, filePath);

            ps.executeUpdate();
        }
    }
    public int getPendingAssignmentCount(int studentId, int classId, int divisionId) {

    String sql =
        "SELECT COUNT(*) " +
        "FROM assignments A " +
        "WHERE A.class_id = ? AND A.division_id = ? " +
        "AND A.assignment_id NOT IN ( " +
        "    SELECT assignment_id FROM submissions WHERE student_id = ? " +
        ")";

    try (Connection conn = DBUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, classId);
        ps.setInt(2, divisionId);
        ps.setInt(3, studentId);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return 0;
}
    // ================= PARENT DASHBOARD SUPPORT =================

// Total assignments for a student (parent view)
public int getTotalAssignmentsForStudent(int studentId) {

    String sql = "SELECT COUNT(*) FROM assignments";

    try (Connection conn = DBUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return 0;
}

// Pending assignments for a student (parent view)
public int getPendingAssignmentsForStudent(int studentId) {

    String sql =
        "SELECT COUNT(*) FROM assignments A " +
        "WHERE A.assignment_id NOT IN (" +
        "   SELECT assignment_id FROM submissions WHERE student_id = ?" +
        ")";

    try (Connection conn = DBUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return 0;
}


}