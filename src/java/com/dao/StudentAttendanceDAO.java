package com.dao;

import com.db.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO for student attendance and related notifications.
 */
public class StudentAttendanceDAO {

    // ================= EXISTING METHODS (UNCHANGED) =================

    public Map<String, Integer> getMonthlyAttendance(int studentId) {
        Map<String, Integer> monthlyAttendance = new LinkedHashMap<>();
        String sql =
            "SELECT DATE_FORMAT(`date`, '%m') AS month, " +
            "SUM(attended_periods) AS totalAttended, " +
            "SUM(total_periods) AS totalPeriods " +
            "FROM ty_attendance_system.attendance " +
            "WHERE student_id = ? " +
            "GROUP BY month " +
            "ORDER BY month ASC";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String month = rs.getString("month");
                    int totalAttended = rs.getInt("totalAttended");
                    int totalPeriods = rs.getInt("totalPeriods");

                    int percentage = 0;
                    if (totalPeriods > 0) {
                        percentage = (int) Math.round(((double) totalAttended / totalPeriods) * 100);
                    }
                    monthlyAttendance.put(month, Math.min(percentage, 100));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return monthlyAttendance;
    }

    public Map<String, Integer> getSubjectWiseAttendance(int studentId) {
        Map<String, Integer> subjectAttendance = new LinkedHashMap<>();
        String sql =
            "SELECT COALESCE(sub.subject_name, a.subject_id) AS subjectKey, " +
            "SUM(a.attended_periods) AS totalAttended, " +
            "SUM(a.total_periods) AS totalPeriods " +
            "FROM ty_attendance_system.attendance a " +
            "LEFT JOIN ty_attendance_system.subjects sub ON a.subject_id = sub.subject_id " +
            "WHERE a.student_id = ? " +
            "GROUP BY subjectKey";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int attended = rs.getInt("totalAttended");
                    int total = rs.getInt("totalPeriods");
                    int percent = total > 0 ? (int)((double) attended / total * 100) : 0;
                    subjectAttendance.put(rs.getString("subjectKey"), Math.min(percent, 100));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return subjectAttendance;
    }

    public int getOverallAttendance(int studentId) {
        String sql = "SELECT SUM(attended_periods) AS attended, SUM(total_periods) AS total " +
                     "FROM ty_attendance_system.attendance WHERE student_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int attended = rs.getInt("attended");
                    int total = rs.getInt("total");
                    return total > 0 ? (int)((double) attended / total * 100) : 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ================= 🔔 NOTIFICATION METHODS (NEW) =================

    // 🔹 Get Parent ID for student
    public int getParentIdByStudent(int studentId) {

    String sql = "SELECT parent_id FROM parents WHERE student_id = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("parent_id");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return 0;
}
public int getParentUserIdByStudent(int studentId) {

    String sql = "SELECT user_id FROM parents WHERE student_id = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("user_id");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return 0;
}

public int getUserIdByStudentId(int studentId) {

    String sql = "SELECT user_id FROM students WHERE student_id = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("user_id");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return 0;
}

public String getStudentEmail(int studentId) {

    String email = "";

    String sql = "SELECT email FROM students WHERE student_id=?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            email = rs.getString("email");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return email;
}

public String getParentEmail(int studentId) {

    String email = "";

    String sql = "SELECT p.email FROM parents p WHERE p.student_id=?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            email = rs.getString("email");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return email;
}



    // 🔹 Check if attendance below threshold
    public boolean isAttendanceBelowThreshold(int studentId, int threshold) {
        int overall = getOverallAttendance(studentId);
        return overall < threshold;
    }

    // 🔹 Create notification message
    public String generateAttendanceAlertMessage(String studentName, int percentage) {
        return "⚠ Attendance Alert: " + studentName +
               "'s attendance is " + percentage + "%. Minimum required is 75%.";
    }
    
    
}
