package com.auth;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.db.DBUtil;

@WebServlet("/SubmitAssignmentServlet")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 1024 * 1024 * 20,
    maxRequestSize = 1024 * 1024 * 50
)
public class SubmitAssignmentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int assignmentId = Integer.parseInt(request.getParameter("assignmentId"));
        int studentId = (int) request.getSession().getAttribute("studentId");

        Part filePart = request.getPart("file");

        // ✅ JAVA 8 SAFE filename extraction
        String fileName = new File(filePart.getSubmittedFileName()).getName();

        // Save inside web/uploads/submissions
        String uploadDir = getServletContext().getRealPath("/uploads/submissions");
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fullPath = uploadDir + File.separator + fileName;
        filePart.write(fullPath);

        // Relative path stored in DB
        String dbPath = "uploads/submissions/" + fileName;

        try (Connection con = DBUtil.getConnection()) {

    String sql = "INSERT INTO submissions "
            + "(assignment_id, student_id, submission_filename, submission_path, status) "
            + "VALUES (?, ?, ?, ?, 'SUBMITTED')";

    PreparedStatement ps = con.prepareStatement(sql);
    ps.setInt(1, assignmentId);
    ps.setInt(2, studentId);
    ps.setString(3, fileName);
    ps.setString(4, dbPath);

    ps.executeUpdate();

    // ⭐ DEBUG PRINT
    System.out.println("Assignment saved successfully");

    // ⭐ MAIL FEATURE
    com.dao.StudentDAO sdao = new com.dao.StudentDAO();
    String studentEmail = sdao.getStudentEmail(studentId);

    System.out.println("Student Email = " + studentEmail);

    String subject = "Assignment Submission Confirmation";

    String message =
"Subject: Assignment Submission Confirmation\n\n" +

"Dear Student,\n\n" +

"This is to inform you that your assignment has been successfully submitted in the College ERP System.\n\n" +

"Submission Details:\n" +
"• Assignment ID      : " + assignmentId + "\n" +
"• Submitted File     : " + fileName + "\n" +
"• Submission Date    : " + new java.util.Date() + "\n\n" +

"Kindly retain this email for your academic reference.\n" +
"If you have any queries, please contact your subject faculty.\n\n" +

"Best Regards,\n" +
"Academic Administration\n" +
"College ERP System";

    try {
        com.util.EmailUtil.sendEmail(studentEmail, subject, message);
        System.out.println("Mail sent successfully");
    } catch (Exception e) {
        System.out.println("Mail sending failed");
        e.printStackTrace();
    }

} catch (Exception e) {
    e.printStackTrace();
    throw new ServletException(e);
}

response.sendRedirect("ViewStudentAssignments");
    }
}