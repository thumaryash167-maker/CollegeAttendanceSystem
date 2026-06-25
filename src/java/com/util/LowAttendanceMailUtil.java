package com.util;

import com.db.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LowAttendanceMailUtil {

    public static void sendParentLowAttendanceMail(
            int studentId,
            String studentName,
            int attendancePercent
    ) {

        Connection con = null;

        try {
            con = DBUtil.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "SELECT p.email " +
                "FROM parents p " +
                "JOIN students s ON p.student_id = s.student_id " +
                "WHERE s.student_id = ?"
            );
            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return;

            String parentEmail = rs.getString("email");

            if (parentEmail == null || parentEmail.trim().isEmpty()) return;

            String subject = "Low Attendance Alert - " + studentName;

            String body =
                "Dear Parent,\n\n" +
                "This is to inform you that your ward's attendance is low.\n\n" +
                "Student Name : " + studentName + "\n" +
                "Attendance   : " + attendancePercent + "%\n\n" +
                "Kindly ensure regular attendance.\n\n" +
                "Regards,\n" +
                "College Management";

            EmailUtil.sendEmail(parentEmail, subject, body);

            System.out.println("Low attendance email sent to " + parentEmail);

        } catch (Exception e) {
            System.out.println("Low attendance email failed");
            e.printStackTrace();
        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception ignored) {}
        }
    }
}
