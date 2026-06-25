package com.auth;

import com.dao.TeacherDashboardDAO;
import java.io.IOException;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/TeacherDashboard")
public class TeacherDashboardServlet extends HttpServlet {

    private final TeacherDashboardDAO dao = new TeacherDashboardDAO();

    @Override
protected void doGet(HttpServletRequest req, HttpServletResponse res)
        throws IOException, ServletException {

    HttpSession session = req.getSession(false);

    // 🔒 SESSION SAFETY CHECK
    if (session == null || session.getAttribute("teacherId") == null) {
        res.sendRedirect("login.html");
        return;
    }

    Integer teacherId = (Integer) session.getAttribute("teacherId");

    try {
        req.setAttribute("totalClasses", dao.getTotalClasses(teacherId));
        req.setAttribute("totalStudents", dao.getTotalStudents(teacherId));
        req.setAttribute("pendingGrading", dao.getPendingGrading(teacherId));
        req.setAttribute("lateSubmissions", dao.getLateSubmissions(teacherId));

        // ✅ TODAY LECTURES
        req.setAttribute("todayLectures", dao.getTodayLectures(teacherId));

        req.setAttribute("todayDate", java.time.LocalDate.now());

        req.getRequestDispatcher("/teacher.jsp").forward(req, res);

    } catch (Exception e) {
        e.printStackTrace();
        req.setAttribute("dashboardError", true);
        req.getRequestDispatcher("/teacher.jsp").forward(req, res);
    }
}

}


