package com.auth;

import com.dao.NotificationDAO;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewStudentNotifications")
public class ViewStudentNotificationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");

        NotificationDAO dao = new NotificationDAO();

        // ✅ FETCH NOTIFICATIONS (correct method)
        List<Map<String, String>> notifications =
                dao.getNotifications(studentId, "STUDENT");

        // ✅ MARK ALL AS READ
        for (Map<String, String> n : notifications) {
            dao.markAsRead(Integer.parseInt(n.get("notification_id")));
        }

        // ✅ SEND TO JSP
        request.setAttribute("notifications", notifications);
        request.setAttribute("section", "notifications");

        request.getRequestDispatcher("student.jsp").forward(request, response);
    }
}
