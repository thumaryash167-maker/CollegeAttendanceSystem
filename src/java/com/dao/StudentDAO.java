package com.dao;

import com.db.DBUtil;
import com.model.Student;
import java.sql.*;

public class StudentDAO {

    public Student getStudentFullProfile(int studentId) {

        Student student = null;

        String sql =
            "SELECT s.student_id, s.student_name, s.roll_no, s.email, " +
            "s.academic_year, " +
            "c.class_name, d.division_name, " +
            "p.parent_name, p.contact_no " +
            "FROM students s " +
            "LEFT JOIN classes c ON s.class_id = c.class_id " +
            "LEFT JOIN divisions d ON s.division_id = d.division_id " +
            "LEFT JOIN parents p ON s.parent_id = p.parent_id " +
            "WHERE s.student_id = ?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                student = new Student(
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getString("roll_no"),
                    rs.getString("email"),
                    rs.getString("class_name"),
                    rs.getString("division_name"),
                    rs.getString("academic_year"), // ✅ FIXED
                    rs.getString("parent_name"),
                    rs.getString("contact_no")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return student;
    }
    
    public String getStudentEmail(int studentId) {

    String email = null;

    try (Connection con = DBUtil.getConnection()) {

        String sql = "SELECT email FROM students WHERE student_id=?";
        PreparedStatement ps = con.prepareStatement(sql);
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
}
