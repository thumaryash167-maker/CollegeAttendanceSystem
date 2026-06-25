package com.dao;

import com.db.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RailwayConcessionDAO {

    /**
     * Check if student already applied for railway concession
     */
    public boolean hasAlreadyApplied(int studentId) {

        String sql = "SELECT COUNT(*) FROM railway_concessions WHERE student_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
