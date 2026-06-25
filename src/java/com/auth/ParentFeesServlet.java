package com.auth;

import com.dao.FeeDAO;
import com.dao.ParentDAO;
import com.model.Fee;

import java.io.IOException;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/ParentFees")
public class ParentFeesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("ParentFeesServlet HIT");

        try {
            int userId = (int) request.getSession().getAttribute("userId");

            Map<String, Object> parentData = ParentDAO.getParentByUserId(userId);
            int studentId = (int) parentData.get("student_id");

            FeeDAO dao = new FeeDAO();
            Fee fee = dao.getFeeByStudent(studentId);

            request.setAttribute("fee", fee);
            request.getRequestDispatcher("/parentFees.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("ParentDashboard");
        }
    }
}
