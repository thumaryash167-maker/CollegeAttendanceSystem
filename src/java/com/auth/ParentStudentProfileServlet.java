/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.auth;

import com.dao.ParentDAO;
import com.dao.StudentDAO;
import com.model.Student;
import java.util.Map;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ParentStudentProfile")
public class ParentStudentProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        try {
            // 1. Parent → Student mapping
            Map<String, Object> parentData =
                    ParentDAO.getParentByUserId(userId);

            int studentId = (int) parentData.get("student_id");

            // 2. Use StudentDAO (IMPORTANT)
            StudentDAO dao = new StudentDAO();
            Student student = dao.getStudentFullProfile(studentId);

            // DEBUG SAFETY
            if (student == null) {
                System.out.println("Student not found for ID: " + studentId);
            }

            // 3. Send to JSP
            request.setAttribute("student", student);
            request.getRequestDispatcher("parentStudentProfile.jsp")
                   .forward(request, response);
            


        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ParentDashboard");
        }
    }
}
