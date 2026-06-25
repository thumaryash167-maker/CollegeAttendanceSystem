package com.auth;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.dao.NotificationDAO;
import com.dao.RailwayConcessionDAO;

@WebServlet("/ViewStudentServices")
public class ViewStudentServices extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        request.setAttribute("alreadyApplied", false); // temp safe
        request.setAttribute("section", "services");

        request.getRequestDispatcher("student.jsp")
               .forward(request, response);
    }
}


