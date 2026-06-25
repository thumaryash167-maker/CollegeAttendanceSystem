package com.auth;

import javax.servlet.*;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;

@WebServlet("/UploadProfilePhoto")
@MultipartConfig
public class UploadProfilePhotoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int studentId = (int) session.getAttribute("studentId");

        Part filePart = request.getPart("profilePhoto");
        if (filePart == null || filePart.getSize() == 0) {
            response.sendRedirect("ViewStudentProfile");
            return;
        }

        // Path inside Web Pages
        String uploadPath = getServletContext()
                .getRealPath("/uploads/profile");

        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        String fileName = "student_" + studentId + ".jpg";

        File file = new File(uploadDir, fileName);

        try (InputStream in = filePart.getInputStream();
             FileOutputStream out = new FileOutputStream(file)) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }

        response.sendRedirect("ViewStudentProfile");
    }
}
