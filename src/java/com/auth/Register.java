package com.auth;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

// Ensure this matches your form action="Register"
@WebServlet("/Register")
public class Register extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ty_attendance_system";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "thumar";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // 1. Get Common Parameters
        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role").toUpperCase(); // CRITICAL: Get role from form
        
        // --- Teacher-specific parameter (Must be handled if the role is TEACHER) ---
        
        String defaultStatus = "ACTIVE";

        Connection con = null;
        PreparedStatement psUser = null;
        PreparedStatement psProfile = null; // Single PS for the profile table (Student or Teacher)
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            con.setAutoCommit(false); // Start transaction

            // 1️⃣ Insert into userss (Common step for all roles)
            String userSql = "INSERT INTO userss (full_name, email, username, password, role, status) VALUES (?,?,?,?,?,?)";
            psUser = con.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);

            psUser.setString(1, fullName);
            psUser.setString(2, email);
            psUser.setString(3, username);
            psUser.setString(4, password);
            psUser.setString(5, role); // Use the role submitted by the form
            psUser.setString(6, defaultStatus);

            psUser.executeUpdate();

            // 2️⃣ Get user_id (CRITICAL LINK)
            rs = psUser.getGeneratedKeys();
            int userId;
            if (rs.next()) {
                userId = rs.getInt(1);
            } else {
                throw new SQLException("User ID not generated.");
            }

            // 🔑 3️⃣ ROLE-BASED INSERTION LOGIC
            if ("TEACHER".equals(role)) {
               
                // Insert into teachers table (Dual-table insertion complete)
                String teacherSql =
                    "INSERT INTO teachers (user_id, teacher_name, email) VALUES (?,?,?)";

                psProfile = con.prepareStatement(teacherSql);
                psProfile.setInt(1, userId);
                psProfile.setString(2, fullName);
                psProfile.setString(3, email);
                

                psProfile.executeUpdate();
                
} else if ("STUDENT".equals(role)) {

    String rollNo = "R" + userId;

    // ✅ class_id & division_id intentionally NULL
    String studentSql =
        "INSERT INTO students (user_id, student_name, roll_no, email, class_id, division_id) " +
        "VALUES (?,?,?,?,NULL,NULL)";

    psProfile = con.prepareStatement(studentSql);
    psProfile.setInt(1, userId);
    psProfile.setString(2, fullName);
    psProfile.setString(3, rollNo);
    psProfile.setString(4, email);

    psProfile.executeUpdate();
}
            else if ("PARENT".equals(role)) {

    String studentRollNo = request.getParameter("studentRollNo");

    if (studentRollNo == null || studentRollNo.trim().isEmpty()) {
        throw new Exception("Student roll number required for parent");
    }

    // 1️⃣ Find student_id using roll_no
    PreparedStatement psStudent = con.prepareStatement(
        "SELECT student_id FROM students WHERE roll_no=?"
    );
    psStudent.setString(1, studentRollNo);
    ResultSet rsStudent = psStudent.executeQuery();

    if (!rsStudent.next()) {
        throw new Exception("Invalid student roll number");
    }

    int studentId = rsStudent.getInt("student_id");

    // 2️⃣ Insert parent WITH student_id (Java 8 compatible)
    String parentSql =
        "INSERT INTO parents (user_id, student_id, parent_name, email) " +
        "VALUES (?,?,?,?)";

    psProfile = con.prepareStatement(parentSql);
    psProfile.setInt(1, userId);
    psProfile.setInt(2, studentId);
    psProfile.setString(3, fullName);
    psProfile.setString(4, email);

    psProfile.executeUpdate();
}


            // NOTE: If role is PARENT, you might just skip this block if no 'parents' table exists,
            // or add an 'else if' block for parent-specific data.

            // 4️⃣ Commit the transaction (only happens if the role-specific insert succeeded)
            con.commit();

            response.sendRedirect("login.html?registration=success");
            

        } catch (Exception e) {
            e.printStackTrace();
            try { if (con != null) con.rollback(); } catch (Exception ex) {} // Rollback on failure
            response.sendRedirect("register.html?error=" + java.net.URLEncoder.encode(e.getMessage(), "UTF-8"));

        } finally {
            // Close all resources
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (psProfile != null) psProfile.close(); } catch (Exception e) {}
            try { if (psUser != null) psUser.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}