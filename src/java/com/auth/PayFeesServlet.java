package com.auth;

import com.db.DBUtil;
import com.model.FeeReceipt;
import com.util.EmailUtil;
import com.util.HtmlToPdfUtil;
import com.util.JspRenderUtil;
import com.util.JspToHtmlUtil;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/PayFees")
public class PayFeesServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int feeId = Integer.parseInt(request.getParameter("feeId"));
        String paymentMode = request.getParameter("paymentMode");

        String receiptNo = "RCPT-" + System.currentTimeMillis();
        Connection con = null;

        try {
            con = DBUtil.getConnection();
            con.setAutoCommit(false);

            /* ===============================
               1️⃣ Prevent double payment
            =============================== */
            PreparedStatement psCheck = con.prepareStatement(
                "SELECT status FROM fees WHERE fee_id=? FOR UPDATE"
            );
            psCheck.setInt(1, feeId);
            ResultSet rsCheck = psCheck.executeQuery();

            if (rsCheck.next() && "PAID".equals(rsCheck.getString("status"))) {
                con.rollback();
                response.sendRedirect("ParentFees.jsp?msg=already_paid");
                return;
            }

            /* ===============================
               2️⃣ Mark fee as PAID
            =============================== */
            PreparedStatement ps1 = con.prepareStatement(
                "UPDATE fees SET status='PAID', paid_on=NOW(), receipt_no=?, payment_mode=? WHERE fee_id=?"
            );
            ps1.setString(1, receiptNo);
            ps1.setString(2, paymentMode);
            ps1.setInt(3, feeId);
            ps1.executeUpdate();

            /* ===============================
               3️⃣ Insert receipt record
            =============================== */
            PreparedStatement ps2 = con.prepareStatement(
                "INSERT INTO fee_receipts (fee_id, receipt_no, generated_on) VALUES (?, ?, NOW())"
            );
            ps2.setInt(1, feeId);
            ps2.setString(2, receiptNo);
            ps2.executeUpdate();

            /* ===============================
               4️⃣ Commit payment
            =============================== */
            con.commit();

            /* ===============================
               5️⃣ Fetch receipt data
            =============================== */
            FeeReceipt receipt = null;

            PreparedStatement psR = con.prepareStatement(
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
            psR.setInt(1, feeId);
            ResultSet rsR = psR.executeQuery();

            if (rsR.next()) {
    receipt = new FeeReceipt();
    receipt.setStudentName(rsR.getString("student_name"));
    receipt.setRollNo(rsR.getString("roll_no"));
    receipt.setClassName(rsR.getString("class_name"));
    receipt.setDivisionName(rsR.getString("division_name"));
    receipt.setAcademicYear(rsR.getString("academic_year"));
    receipt.setReceiptNo(rsR.getString("receipt_no"));
    receipt.setPaymentDate(rsR.getTimestamp("paid_on"));
    receipt.setTotalAmount(rsR.getInt("total_amount"));

    // ✅ ADD THIS BLOCK RIGHT HERE (VERY IMPORTANT)
    int total = receipt.getTotalAmount();

    receipt.setTuitionFee((int) (total * 0.7));
    receipt.setLibraryFee((int) (total * 0.1));
    receipt.setLabFee((int) (total * 0.1));
    receipt.setExamFee(
        total
        - receipt.getTuitionFee()
        - receipt.getLibraryFee()
        - receipt.getLabFee()
    );
}


            /* ===============================
               6️⃣ Fetch parent email
            =============================== */
            String parentEmail = "";

            PreparedStatement psEmail = con.prepareStatement(
                "SELECT p.email FROM fees f " +
                "JOIN parents p ON f.student_id = p.student_id " +
                "WHERE f.fee_id = ?"
            );
            psEmail.setInt(1, feeId);
            ResultSet rsEmail = psEmail.executeQuery();

            if (rsEmail.next()) {
                parentEmail = rsEmail.getString("email");
            }

            String subject = "Fee Payment Successful - Receipt " + receiptNo;

            String body =
                "Dear Parent,\n\n" +
                "Your fee payment has been successfully completed.\n\n" +
                "Receipt No   : " + receiptNo + "\n" +
                "Payment Mode : " + paymentMode + "\n" +
                "Paid On      : " + new java.util.Date() + "\n\n" +
                "Thank you,\nCollege Management";

            /* ===============================
               7️⃣ SEND EMAIL WITH SAME JSP PDF
            =============================== */
            if (parentEmail != null && !parentEmail.trim().isEmpty() && receipt != null) {

                try {
                    // 🔥 Render SAME JSP used for web receipt
// make receipt available to JSP
request.setAttribute("receipt", receipt);

// render JSP → HTML
String html = JspRenderUtil.renderJsp(
        getServletContext(),
        request,
        response,
        "/feeReceipt.jsp"
);

// convert HTML → PDF
byte[] pdf = HtmlToPdfUtil.convert(html);

// send email
EmailUtil.sendEmailWithAttachment(
        parentEmail,
        subject,
        body,
        pdf,
        "Fee_Receipt_" + receipt.getReceiptNo() + ".pdf"
);



                    PreparedStatement psMail =
                        con.prepareStatement("UPDATE fees SET email_sent=1 WHERE fee_id=?");
                    psMail.setInt(1, feeId);
                    psMail.executeUpdate();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            /* ===============================
               8️⃣ Redirect
            =============================== */
            response.sendRedirect("ViewFeeReceipt?feeId=" + feeId);

        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (con != null) con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            throw new ServletException(e);

        } finally {
            try {
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
