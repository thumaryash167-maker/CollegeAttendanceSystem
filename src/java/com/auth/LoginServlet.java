package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String sql =
            "SELECT u.user_id, u.full_name, u.role, " +
            "t.teacher_id, " +
            "s.student_id, s.class_id, s.division_id, " +
            "p.parent_id " +
            "FROM userss u " +
            "LEFT JOIN teachers t ON u.user_id = t.user_id " +
            "LEFT JOIN students s ON u.user_id = s.user_id " +
            "LEFT JOIN parents  p ON u.user_id = p.user_id " +
            "WHERE u.username=? AND u.password=?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");
                    String fullName = rs.getString("full_name");
                    String role = rs.getString("role");

                    HttpSession session = request.getSession(true);
                    session.setAttribute("userId", userId);
                    session.setAttribute("fullName", fullName);
                    session.setAttribute("role", role);

                    // ================= ADMIN =================
                    if ("ADMIN".equalsIgnoreCase(role)) {
                        response.sendRedirect("admin.jsp");
                        return;
                    }

                    // ================= TEACHER =================
                    if ("TEACHER".equalsIgnoreCase(role)) {

                        int teacherId = rs.getInt("teacher_id");

                        if (teacherId > 0) {
                            session.setAttribute("teacherId", teacherId);
                            response.sendRedirect("TeacherDashboard");
                            return;
                        } else {
                            response.sendRedirect("login.html?error=TeacherProfileMissing");
                            return;
                        }
                    }

                    // ================= STUDENT =================
                    if ("STUDENT".equalsIgnoreCase(role)) {

                        int studentId = rs.getInt("student_id");
                        int classId = rs.getInt("class_id");
                        int divisionId = rs.getInt("division_id");

                        System.out.println("=== STUDENT LOGIN DEBUG ===");
                        System.out.println("studentId = " + studentId);
                        System.out.println("classId = " + classId);
                        System.out.println("divisionId = " + divisionId);

                        if (studentId > 0) {
                            session.setAttribute("studentId", studentId);
                            session.setAttribute("classId", classId);
                            session.setAttribute("divisionId", divisionId);

                            response.sendRedirect("ViewStudentDashboard");
                            return;
                        } else {
                            response.sendRedirect("login.html?error=StudentProfileMissing");
                            return;
                        }
                    }

                    // ================= PARENT =================
if ("PARENT".equalsIgnoreCase(role)) {

    int parentId = rs.getInt("parent_id");

    System.out.println("=== PARENT LOGIN DEBUG ===");
    System.out.println("parentId = " + parentId);

    if (parentId > 0) {

        session.setAttribute("parentId", parentId); // VERY IMPORTANT
        session.setAttribute("role", "PARENT");

        response.sendRedirect(
            request.getContextPath() + "/ParentDashboard"
        );
        return;

    } else {
        response.sendRedirect("login.html?error=ParentProfileMissing");
        return;
    }
}

                    

                    // ================= UNKNOWN ROLE =================
                    response.sendRedirect("login.html?error=invalidrole");

                } else {
                    response.sendRedirect("login.html?error=invalidcredentials");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?error=systemerror");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.html");
    }
}
