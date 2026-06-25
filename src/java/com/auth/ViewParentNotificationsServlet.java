package com.auth;

import com.dao.NotificationDAO;
import com.model.Notification;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/ViewParentNotifications")
public class ViewParentNotificationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int parentUserId = (int) session.getAttribute("userId");

        List<Notification> notifications =
                NotificationDAO.getParentNotifications(parentUserId);

        request.setAttribute("notifications", notifications);
        request.getRequestDispatcher("parentNotifications.jsp")
               .forward(request, response);
    }
}






