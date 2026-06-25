package com.auth;

import com.dao.StudentAttendanceDAO;
import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewSubjectAttendance")
public class SubjectWiseAttendanceServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");

        StudentAttendanceDAO dao = new StudentAttendanceDAO();
        Map<String, Integer> subjectData = dao.getSubjectWiseAttendance(studentId);

        request.setAttribute("subjectWiseData", subjectData);
        request.setAttribute("section", "subject");

        request.getRequestDispatcher("student.jsp").forward(request, response);
    }
}