package com.auth;

import com.db.DBUtil;
import com.model.AdminPaymentView;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/AdminPaymentHistory")
public class AdminPaymentHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<AdminPaymentView> payments = new ArrayList<>();

        try (Connection con = DBUtil.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
    "SELECT s.student_name, s.roll_no, " +
    "c.class_name, d.division_name, " +
    "f.academic_year, f.total_amount, " +
    "f.status, f.receipt_no, f.paid_on, " +
    "f.payment_mode " +   // ✅ COMMA FIXED
    "FROM fees f " +
    "JOIN students s ON f.student_id = s.student_id " +
    "JOIN classes c ON s.class_id = c.class_id " +
    "JOIN divisions d ON s.division_id = d.division_id " +
    "ORDER BY f.status ASC, f.paid_on DESC"
);


            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AdminPaymentView p = new AdminPaymentView();
                p.setStudentName(rs.getString("student_name"));
                p.setRollNo(rs.getString("roll_no"));
                p.setClassName(rs.getString("class_name"));
                p.setDivisionName(rs.getString("division_name"));
                p.setAcademicYear(rs.getString("academic_year"));
                p.setTotalAmount(rs.getInt("total_amount"));
                p.setStatus(rs.getString("status"));
                p.setReceiptNo(rs.getString("receipt_no"));
                p.setPaidOn(rs.getTimestamp("paid_on"));
                p.setPaymentMode(rs.getString("payment_mode"));


                payments.add(p);
            }

            request.setAttribute("payments", payments);
            request.getRequestDispatcher("adminPaymentHistory.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
