package com.auth;

import com.dao.ParentDAO;
import com.dao.StudentAttendanceDAO;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/ParentDashboard")
public class ParentDashboardServlet extends HttpServlet {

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
            Map<String, Object> parentData =
                    ParentDAO.getParentByUserId(userId);

            if (parentData.isEmpty()) {
                request.setAttribute("error", "Parent record not linked");
                request.getRequestDispatcher("parentDashboard.jsp")
                       .forward(request, response);
                return;
            }

            int studentId = (int) parentData.get("student_id");

            int attendance =
                    ParentDAO.getOverallAttendance(studentId);

            Map<Integer, Integer> monthlyAttendance =
                    ParentDAO.getMonthlyAttendance(studentId);

            StudentAttendanceDAO attendanceDAO = new StudentAttendanceDAO();
            Map<String, Integer> subjectWiseAttendance =
                    attendanceDAO.getSubjectWiseAttendance(studentId);

            request.setAttribute("monthlyAttendance", monthlyAttendance);
            request.setAttribute("subjectWiseAttendance", subjectWiseAttendance);

            request.setAttribute("parentName", parentData.get("parent_name"));
            request.setAttribute("attendance", attendance);

            request.getRequestDispatcher("parentDashboard.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html");
        }
    }
}
