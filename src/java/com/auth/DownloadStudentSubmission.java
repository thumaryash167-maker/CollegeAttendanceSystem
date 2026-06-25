package com.auth;

import com.db.DBUtil;
import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DownloadStudentSubmission")
public class DownloadStudentSubmission extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int submissionId = Integer.parseInt(request.getParameter("submissionId"));

        try (Connection con = DBUtil.getConnection()) {

            String sql = "SELECT submission_path FROM submissions WHERE submission_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, submissionId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                response.sendError(404);
                return;
            }

            String relativePath = rs.getString("submission_path");
            String absolutePath = getServletContext().getRealPath("/") + relativePath;

            File file = new File(absolutePath);

            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + file.getName() + "\"");

            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytes;
                while ((bytes = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytes);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
