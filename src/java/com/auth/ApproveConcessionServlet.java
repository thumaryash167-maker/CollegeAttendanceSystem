package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ApproveConcessionServlet")
public class ApproveConcessionServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String concessionId = request.getParameter("concessionId");

        if (concessionId == null) {
            response.sendRedirect("ViewConcessionRequests");
            return;
        }

        try (Connection con = DBUtil.getConnection()) {

            // 1️⃣ Update concession status
            String updateSql =
                "UPDATE railway_concessions SET status='APPROVED' WHERE concession_id=?";

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, Integer.parseInt(concessionId));
                ps.executeUpdate();
            }

            // 2️⃣ Insert notification (FIXED COLUMN NAMES)
           String notifySql =
    "INSERT INTO notifications (user_id, user_role, title, message) " +
    "SELECT student_id, 'STUDENT', ?, ? " +
    "FROM railway_concessions WHERE concession_id=?";


            try (PreparedStatement ps = con.prepareStatement(notifySql)) {
                ps.setString(1, "Railway Concession Approved");
                ps.setString(2,
                    "Your railway concession has been approved. Please collect the physical copy from admin office."
                );
                ps.setInt(3, Integer.parseInt(concessionId));
                ps.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        response.sendRedirect("ViewConcessionRequests");
    }
}
