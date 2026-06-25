package com.auth;

import com.db.DBUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/TeacherTodaySchedule")
public class TeacherTodayScheduleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.getWriter().write("[]");
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            response.getWriter().write("[]");
            return;
        }

        Integer teacherId = null;

        try (Connection con = DBUtil.getConnection()) {

            // ✅ STEP 1: Get teacher_id from user_id
            String teacherSql = "SELECT teacher_id FROM teachers WHERE user_id = ?";
            try (PreparedStatement ps = con.prepareStatement(teacherSql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    teacherId = rs.getInt("teacher_id");
                }
            }

            if (teacherId == null) {
                response.getWriter().write("[]");
                return;
            }

            // ✅ STEP 2: Fetch today's lecture schedule
            String scheduleSql =
                "SELECT ls.schedule_id, s.subject_name, c.class_name, d.division_name, " +
                "ls.start_time, ls.total_periods " +
                "FROM lecture_schedule ls " +
                "JOIN subjects s ON ls.subject_id = s.subject_id " +
                "JOIN classes c ON ls.class_id = c.class_id " +
                "JOIN divisions d ON ls.division_id = d.division_id " +
                "WHERE ls.teacher_id = ? " +
                "AND ls.lecture_date = CURDATE() " +
                "AND ls.status = 'ACTIVE' " +
                "ORDER BY ls.start_time";

            JsonArray arr = new JsonArray();

            try (PreparedStatement ps = con.prepareStatement(scheduleSql)) {
                ps.setInt(1, teacherId);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    JsonObject o = new JsonObject();
                    o.addProperty("scheduleId", rs.getInt("schedule_id"));
                    o.addProperty("subject", rs.getString("subject_name"));
                    o.addProperty("className", rs.getString("class_name"));
                    o.addProperty("division", rs.getString("division_name"));
                    o.addProperty("time", rs.getString("start_time"));
                    o.addProperty("periods", rs.getInt("total_periods"));
                    arr.add(o);
                }
            }

            response.getWriter().write(arr.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("[]");
        }
    }
}
