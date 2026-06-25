package com.auth;

import com.db.DBUtil;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UploadAssignment")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2, // 2MB
    maxFileSize = 1024 * 1024 * 10,      // 10MB
    maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class UploadAssignmentServlet extends HttpServlet {

    // ✅ PERMANENT EXTERNAL UPLOAD DIRECTORY
    private static final String BASE_UPLOAD_DIR =
            "C:/CollegeAttendanceUploads/assignments";

    // ---------------- HELPER METHODS (UNCHANGED) ----------------

    private List<TakeAttendanceServlet.SelectOption> fetchData(Connection con, String sql) throws SQLException {
        List<TakeAttendanceServlet.SelectOption> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TakeAttendanceServlet.SelectOption(rs.getInt(1), rs.getString(2)));
            }
        }
        return list;
    }

    private List<TakeAttendanceServlet.SelectOption> fetchData(Connection con, String sql, int paramId) throws SQLException {
        List<TakeAttendanceServlet.SelectOption> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, paramId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TakeAttendanceServlet.SelectOption(rs.getInt(1), rs.getString(2)));
                }
            }
        }
        return list;
    }

    // ---------------- GET HANDLER (UNCHANGED) ----------------

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            loadDropdownsAndForward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDropdownsAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        int classId = 0, divisionId = 0;
        try {
            if (request.getParameter("classId") != null)
                classId = Integer.parseInt(request.getParameter("classId"));
            if (request.getParameter("divisionId") != null)
                divisionId = Integer.parseInt(request.getParameter("divisionId"));
        } catch (NumberFormatException ignored) {}

        try (Connection con = DBUtil.getConnection()) {
            request.setAttribute("classes",
                fetchData(con, "SELECT class_id, class_name FROM classes"));

            if (classId > 0) {
                request.setAttribute("divisions",
                    fetchData(con, "SELECT division_id, division_name FROM divisions WHERE class_id=?", classId));
                request.setAttribute("subjects",
                    fetchData(con, "SELECT subject_id, subject_name FROM subjects WHERE class_id=?", classId));
            } else {
                request.setAttribute("divisions", new ArrayList<>());
                request.setAttribute("subjects", new ArrayList<>());
            }

            request.setAttribute("classId", classId);
            request.setAttribute("divisionId", divisionId);

            request.getRequestDispatcher("uploadAssignment.jsp").forward(request, response);
        }
    }

    // ---------------- POST HANDLER (FIXED) ----------------

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Part filePart = request.getPart("assignmentFile");

            // Dropdown change only
            if (filePart == null || filePart.getSize() == 0) {
                loadDropdownsAndForward(request, response);
                return;
            }

            // -------- FORM DATA --------
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String dueDate = request.getParameter("dueDate");
            int classId = Integer.parseInt(request.getParameter("classId"));
            int divisionId = Integer.parseInt(request.getParameter("divisionId"));
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));

            HttpSession session = request.getSession(false);
            int teacherId = (session != null && session.getAttribute("teacherId") != null)
                    ? (Integer) session.getAttribute("teacherId") : 0;

            if (teacherId == 0) {
                response.sendRedirect("login.html?error=Session expired");
                return;
            }

            // -------- FILE SAVE (FIXED) --------

            File uploadDir = new File(BASE_UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String originalFileName = Paths.get(filePart.getSubmittedFileName())
                    .getFileName().toString();

            String fileName = title.replaceAll("[^a-zA-Z0-9.-]", "_")
                    + "_" + System.currentTimeMillis()
                    + "_" + originalFileName;

            File file = new File(uploadDir, fileName);
            filePart.write(file.getAbsolutePath());

            // -------- DB SAVE (FIXED) --------

            String sql = "INSERT INTO assignments " +
                    "(title, description, class_id, division_id, subject_id, due_date, file_path, uploaded_by_teacher_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, title);
                ps.setString(2, description);
                ps.setInt(3, classId);
                ps.setInt(4, divisionId);
                ps.setInt(5, subjectId);
                ps.setDate(6, java.sql.Date.valueOf(dueDate));

                // ✅ ONLY FILENAME STORED
                ps.setString(7, fileName);
                ps.setInt(8, teacherId);

                ps.executeUpdate();
            }

            response.sendRedirect("teacher.jsp?message=Assignment uploaded successfully");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=Upload failed");
        }
    }
}
