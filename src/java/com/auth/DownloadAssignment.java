package com.auth;

import com.db.DBUtil;
import java.io.*;
import java.sql.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DownloadAssignment")
public class DownloadAssignment extends HttpServlet {

    private static final String BASE_UPLOAD_DIR =
            "C:/CollegeAttendanceUploads/assignments";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int assignmentId = Integer.parseInt(request.getParameter("assignmentId"));

        try (Connection con = DBUtil.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                "SELECT file_path FROM assignments WHERE assignment_id=?"
            );
            ps.setInt(1, assignmentId);

            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                response.sendError(404, "Assignment not found");
                return;
            }

            String fileName = rs.getString("file_path");

            File file = new File(BASE_UPLOAD_DIR, fileName);
            System.out.println("DOWNLOAD FILE → " + file.getAbsolutePath());

            if (!file.exists()) {
                response.sendError(404, "File missing on server");
                return;
            }

            response.setContentType("application/octet-stream");
            response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + file.getName() + "\""
            );

            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
        }
    }
}
