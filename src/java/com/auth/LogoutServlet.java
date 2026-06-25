package com.auth; // Ensure this matches your package structure

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/Logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 1. Get the current session (do not create a new one if it doesn't exist)
        HttpSession session = request.getSession(false);
        
        // 2. Invalidate the session (removes all stored attributes like userId, role, etc.)
        if (session != null) {
            session.invalidate();
        }
        
        // 3. Redirect the user back to the login page
        // We strip any error parameters before redirecting
        response.sendRedirect("login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Handle POST requests the same way (just call doGet)
        doGet(request, response);
    }
}