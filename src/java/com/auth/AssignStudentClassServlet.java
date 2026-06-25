package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AssignStudentClass")
public class AssignStudentClassServlet extends HttpServlet {

    // ---------- LOAD PAGE ----------
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try (Connection con = DBUtil.getConnection()) {

            // ✅ Students without class (USE student_id)
            List<Map<String, Object>> students = new ArrayList<>();
            ResultSet rs1 = con.prepareStatement(
                "SELECT student_id, student_name FROM students WHERE class_id IS NULL"
            ).executeQuery();

            while (rs1.next()) {
                Map<String, Object> s = new HashMap<>();
                s.put("id", rs1.getInt("student_id"));   // ✅ student_id
                s.put("name", rs1.getString("student_name"));
                students.add(s);
            }

            // Classes
            List<Map<String, Object>> classes = new ArrayList<>();
            ResultSet rs2 = con.prepareStatement(
                "SELECT class_id, class_name FROM classes"
            ).executeQuery();

            while (rs2.next()) {
                Map<String, Object> c = new HashMap<>();
                c.put("id", rs2.getInt("class_id"));
                c.put("name", rs2.getString("class_name"));
                classes.add(c);
            }

            request.setAttribute("students", students);
            request.setAttribute("classes", classes);

            request.getRequestDispatcher("/adminAssignClass.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ---------- ASSIGN ----------
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int studentId  = Integer.parseInt(request.getParameter("studentId")); // ✅ real student_id
        int classId    = Integer.parseInt(request.getParameter("classId"));
        int divisionId = Integer.parseInt(request.getParameter("divisionId"));

        String academicYear = "2025-2026";

        try (Connection con = DBUtil.getConnection()) {

            // 1️⃣ Assign class & division (FIXED WHERE CLAUSE)
            PreparedStatement ps = con.prepareStatement(
                "UPDATE students SET class_id=?, division_id=? WHERE student_id=?"
            );
            ps.setInt(1, classId);
            ps.setInt(2, divisionId);
            ps.setInt(3, studentId);
            ps.executeUpdate();

            // 2️⃣ Check if fee already exists
            PreparedStatement checkFee = con.prepareStatement(
                "SELECT fee_id FROM fees WHERE student_id=? AND academic_year=?"
            );
            checkFee.setInt(1, studentId);
            checkFee.setString(2, academicYear);

            ResultSet rsFee = checkFee.executeQuery();

            // 3️⃣ Insert fee only once
            if (!rsFee.next()) {
                PreparedStatement feePs = con.prepareStatement(
                    "INSERT INTO fees (student_id, academic_year, total_amount, status) " +
                    "SELECT ?, ?, cf.total_amount, 'PENDING' " +
                    "FROM class_fees cf " +
                    "WHERE cf.class_id=? AND cf.academic_year=?"
                );

                feePs.setInt(1, studentId);
                feePs.setString(2, academicYear);
                feePs.setInt(3, classId);
                feePs.setString(4, academicYear);

                feePs.executeUpdate();
            }

            response.sendRedirect("AssignStudentClass?success=1");

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
