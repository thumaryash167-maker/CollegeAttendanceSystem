package com.auth;

import com.model.Student;
import com.db.DBUtil;
import com.dao.TeacherDashboardDAO;


import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/TakeAttendance")
public class TakeAttendanceServlet extends HttpServlet {

    public static class SelectOption {
        private int id;
        private String name;

        public SelectOption(int id, String name) {
            this.id = id;
            this.name = name;
        }
        public int getId() { return id; }
        public String getName() { return name; }
    }

    private List<SelectOption> fetchData(Connection con, String sql) throws SQLException {
        List<SelectOption> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SelectOption(rs.getInt(1), rs.getString(2)));
            }
        }
        return list;
    }

    private List<SelectOption> fetchData(Connection con, String sql, int paramId) throws SQLException {
        List<SelectOption> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, paramId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SelectOption(rs.getInt(1), rs.getString(2)));
                }
            }
        }
        return list;
    }

   @Override
protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

    String lectureIdStr = request.getParameter("scheduleId");
    Integer classId = null;

    try (Connection con = DBUtil.getConnection()) {

        if (lectureIdStr != null && lectureIdStr.matches("\\d+")) {

            int lectureId = Integer.parseInt(lectureIdStr);
            TeacherDashboardDAO dao = new TeacherDashboardDAO();

            try (ResultSet rs = dao.getLectureById(con, lectureId)) {
                if (rs.next()) {
                    request.setAttribute("lectureDate", rs.getDate("lecture_date").toString());
                    request.setAttribute("lectureTime", rs.getString("start_time"));
                    request.setAttribute("classId", rs.getInt("class_id"));
                    request.setAttribute("divisionId", rs.getInt("division_id"));
                    request.setAttribute("subjectId", rs.getInt("subject_id"));
                    request.setAttribute("totalPeriods", rs.getInt("total_periods"));

                    classId = rs.getInt("class_id");
                }
            }
        }

        request.setAttribute("classes",
            fetchData(con, "SELECT class_id, class_name FROM classes ORDER BY class_name"));

        if (classId != null) {
            request.setAttribute("divisions",
                fetchData(con, "SELECT division_id, division_name FROM divisions WHERE class_id=?", classId));

            request.setAttribute("subjects",
                fetchData(con, "SELECT subject_id, subject_name FROM subjects WHERE class_id=?", classId));
        } else {
            request.setAttribute("divisions", new ArrayList<>());
            request.setAttribute("subjects", new ArrayList<>());
        }

        request.getRequestDispatcher("takeAttendance.jsp").forward(request, response);

    } catch (Exception e) {
        e.printStackTrace();
        response.sendRedirect("TeacherDashboard?error=Failed to load attendance page");
    }
}


  


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String date = request.getParameter("lectureDate");
        String lectureTime = request.getParameter("lectureTime");

        String classIdStr = request.getParameter("classId");
        String divisionIdStr = request.getParameter("divisionId");
        String subjectIdStr = request.getParameter("subjectId");
        String totalPeriodsStr = request.getParameter("totalPeriods");

        int classId = 0, divisionId = 0, subjectId = 0, totalPeriods = 1;
        List<Student> studentList = new ArrayList<>();

        try {
            if (classIdStr != null && !classIdStr.isEmpty()) {
                classId = Integer.parseInt(classIdStr);
            } else {
                doGet(request, response);
                return;
            }

            if (divisionIdStr != null && !divisionIdStr.isEmpty()) {
                divisionId = Integer.parseInt(divisionIdStr);   // ✅ FIX
            }

            if (subjectIdStr != null && !subjectIdStr.isEmpty()) {
                subjectId = Integer.parseInt(subjectIdStr);    // ✅ FIX
            }

            totalPeriods = (totalPeriodsStr != null && !totalPeriodsStr.isEmpty())
                    ? Integer.parseInt(totalPeriodsStr)
                    : 1;

        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.sendRedirect("teacher.jsp?error=Invalid selection IDs.");
            return;
        }

        boolean canLoadStudents = divisionId > 0;

        if (canLoadStudents) {
            try (Connection con = DBUtil.getConnection()) {

                // ✅ FIXED SQL (email added)
                String sql = "SELECT student_id, student_name, roll_no, email " +
                             "FROM students WHERE class_id=? AND division_id=? ORDER BY roll_no";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, classId);
                ps.setInt(2, divisionId);

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    studentList.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("roll_no"),
                        rs.getString("email")
                    ));
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        try (Connection con = DBUtil.getConnection()) {

            request.setAttribute("studentList", studentList);
            request.setAttribute("lectureDate", date);
            request.setAttribute("lectureTime", lectureTime);
            request.setAttribute("classId", classId);
            request.setAttribute("divisionId", divisionId);
            request.setAttribute("subjectId", subjectId);
            request.setAttribute("totalPeriods", totalPeriods);

            request.setAttribute("classes",
                fetchData(con, "SELECT class_id, class_name FROM classes ORDER BY class_name"));

            request.setAttribute("divisions",
                fetchData(con, "SELECT division_id, division_name FROM divisions WHERE class_id=?", classId));

            request.setAttribute("subjects",
                fetchData(con, "SELECT subject_id, subject_name FROM subjects WHERE class_id=?", classId));

            request.getRequestDispatcher("takeAttendance.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("TeacherDashboard?error=Failed to reload dropdowns.");
        }
    }
}
