package com.assignments;

import java.io.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DownloadSubmission")
public class DownloadSubmissionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filePath = request.getParameter("path"); 
        String fileName = request.getParameter("filename");

        if (filePath == null || filePath.isEmpty() || fileName == null || fileName.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing file path or name in URL.");
            return;
        }

        File downloadFile;

        // --- CRITICAL FIX: Smart Path Determination ---
        // Check if the path is already absolute (starts with a drive letter, e.g., C:\)
        // This handles older, absolute paths stored directly in the database.
        boolean isAbsolutePath = filePath.matches("^[a-zA-Z]:[/\\\\].*") || filePath.startsWith("/");

        if (isAbsolutePath) {
            // Path is absolute (e.g., C:\COLLEGE\file.jpg). Use it directly.
            downloadFile = new File(filePath);
        } else {
            // Path is relative (e.g., assignments_uploaded/file.pdf). Prepend web app root.
            String appRealPath = getServletContext().getRealPath("/");
            
            // Normalize path separators and prevent double slashes/separators
            String absolutePath = appRealPath + filePath.replaceFirst("^[\\\\/]", "");
            
            downloadFile = new File(absolutePath.replace("/", File.separator));
        }
        // --- END CRITICAL FIX ---


        // --- DEBUGGING OUTPUT (Check your console after running) ---
        System.out.println("--- DOWNLOAD FIX DEBUG ---");
        System.out.println("Path received from DB: " + filePath);
        System.out.println("Is Absolute: " + isAbsolutePath);
        System.out.println("Checking ABSOLUTE path: " + downloadFile.getAbsolutePath());
        System.out.println("File exists: " + downloadFile.exists());
        System.out.println("--------------------------");
        // --- END DEBUGGING OUTPUT ---

        if (!downloadFile.exists()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found on server at: " + downloadFile.getAbsolutePath());
            return;
        }

        // Set response headers and stream the file
        response.setContentType("application/octet-stream");
        response.setContentLength((int) downloadFile.length());
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        try (FileInputStream inStream = new FileInputStream(downloadFile);
             OutputStream outStream = response.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inStream.read(buffer)) != -1) {
                outStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error streaming file.");
        }
    }
}