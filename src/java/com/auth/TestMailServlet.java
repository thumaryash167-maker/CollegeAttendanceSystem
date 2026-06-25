package com.auth;

import com.util.EmailUtil;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/TestMailServlet")
public class TestMailServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");

        try {
            EmailUtil.sendEmail(
                "thumaryash167@gmail.com",   // <-- PUT YOUR EMAIL HERE
                "Test Mail - College System",
                "This is a test email.\n\n" +
                "If you received this mail, JavaMail setup is working correctly.\n\n" +
                "College Attendance & Fees Management System"
            );

            response.getWriter().println("EMAIL SENT SUCCESSFULLY");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("EMAIL FAILED");
        }
    }
}
