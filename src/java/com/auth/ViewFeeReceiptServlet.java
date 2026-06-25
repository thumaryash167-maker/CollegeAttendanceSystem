package com.auth;

import com.db.DBUtil;
import com.model.FeeReceipt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/ViewFeeReceipt")
public class ViewFeeReceiptServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int feeId = Integer.parseInt(request.getParameter("feeId"));

        try (Connection con = DBUtil.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                "SELECT s.student_name, s.roll_no, " +
                "c.class_name, d.division_name, " +
                "f.academic_year, f.total_amount, " +
                "f.receipt_no, f.paid_on " +
                "FROM fees f " +
                "JOIN students s ON f.student_id = s.student_id " +
                "JOIN classes c ON s.class_id = c.class_id " +
                "JOIN divisions d ON s.division_id = d.division_id " +
                "WHERE f.fee_id = ?"
            );

            ps.setInt(1, feeId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                FeeReceipt receipt = new FeeReceipt();
                receipt.setStudentName(rs.getString("student_name"));
                receipt.setRollNo(rs.getString("roll_no"));
                receipt.setClassName(rs.getString("class_name"));
                receipt.setDivisionName(rs.getString("division_name"));
                receipt.setAcademicYear(rs.getString("academic_year"));
                receipt.setReceiptNo(rs.getString("receipt_no"));
                receipt.setPaymentDate(rs.getTimestamp("paid_on"));

                int total = rs.getInt("total_amount");
                receipt.setTotalAmount(total);

                // 🔹 Simple breakup (can be changed later)
                receipt.setTuitionFee((int)(total * 0.7));
                receipt.setLibraryFee((int)(total * 0.1));
                receipt.setLabFee((int)(total * 0.1));
                receipt.setExamFee(total
                        - receipt.getTuitionFee()
                        - receipt.getLibraryFee()
                        - receipt.getLabFee());

                request.setAttribute("receipt", receipt);
                request.getRequestDispatcher("feeReceipt.jsp")
                       .forward(request, response);
            } else {
                response.sendRedirect("ParentFees");
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
