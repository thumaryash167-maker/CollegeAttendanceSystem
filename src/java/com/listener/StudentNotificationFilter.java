package com.listener;

import com.dao.NotificationDAO;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
import java.io.IOException;

@WebFilter("/*")
public class StudentNotificationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("studentId") != null) {

            System.out.println("🔥 StudentNotificationFilter executed");

            int studentId = (int) session.getAttribute("studentId");

            NotificationDAO dao = new NotificationDAO();
            int unreadCount = dao.getUnreadCount(studentId, "STUDENT");

            request.setAttribute("notificationCount", unreadCount);
        }

        chain.doFilter(req, res);
    }
}


