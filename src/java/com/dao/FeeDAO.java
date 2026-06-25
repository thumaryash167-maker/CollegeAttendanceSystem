package com.dao;

import com.db.DBUtil;
import com.model.Fee;
import java.sql.*;

public class FeeDAO {

    // 🔹 Get fee record for a student
    public Fee getFeeByStudent(int studentId) {

        Fee fee = null;

        String sql = "SELECT * FROM fees WHERE student_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                fee = new Fee();
                fee.setFeeId(rs.getInt("fee_id"));
                fee.setStudentId(rs.getInt("student_id"));
                fee.setAcademicYear(rs.getString("academic_year"));
                fee.setTotalAmount(rs.getInt("total_amount"));
                fee.setStatus(rs.getString("status"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return fee;
    }

    // 🔹 Mark fee as PAID
    public void markFeePaid(int feeId) {

        String sql = "UPDATE fees SET status = 'PAID' WHERE fee_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, feeId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
