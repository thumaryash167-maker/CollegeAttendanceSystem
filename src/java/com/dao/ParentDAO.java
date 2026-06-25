package com.dao;

import com.db.DBUtil;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.LinkedHashMap;


public class ParentDAO {

    // Get parent details by user_id
    public static Map<String, Object> getParentByUserId(int userId) throws Exception {
        Map<String, Object> data = new HashMap<>();

        String sql = "SELECT * FROM parents WHERE user_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                data.put("parent_id", rs.getInt("parent_id"));
                data.put("parent_name", rs.getString("parent_name"));
                data.put("student_id", rs.getInt("student_id"));
            }
        }
        return data;
    }

    // Attendance summary for linked student
    public static int getOverallAttendance(int studentId) throws Exception {

        String sql =
        "SELECT IFNULL(SUM(attended_periods) * 100 / SUM(total_periods), 0) " +
        "FROM attendance " +
        "WHERE student_id = ?";


        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }
    
    public static Map<Integer, Integer> getMonthlyAttendance(int studentId) {

    Map<Integer, Integer> data = new LinkedHashMap<>();

    String sql =
        "SELECT MONTH(date) AS month, " +
        "ROUND(SUM(attended_periods) * 100 / SUM(total_periods)) AS percentage " +
        "FROM attendance " +
        "WHERE student_id = ? " +
        "GROUP BY MONTH(date) " +
        "ORDER BY MONTH(date)";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            data.put(rs.getInt("month"), rs.getInt("percentage"));
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return data;
}
    // Get user_id using parent_id
public static int getUserIdByParentId(int parentId) {

    int userId = 0;

    String sql = "SELECT user_id FROM parents WHERE parent_id = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, parentId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            userId = rs.getInt("user_id");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return userId;
}


}
