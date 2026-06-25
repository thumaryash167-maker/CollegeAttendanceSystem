package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/GetDivisions")
public class GetDivisionsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        String classIdStr = req.getParameter("classId");

        if (classIdStr == null || classIdStr.isEmpty()) {
            res.getWriter().write("[]");
            return;
        }

        int classId = Integer.parseInt(classIdStr);

        try (Connection con = DBUtil.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                "SELECT division_id, division_name FROM divisions WHERE class_id=?"
            );
            ps.setInt(1, classId);

            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            while (rs.next()) {
                json.append("{")
                    .append("\"id\":").append(rs.getInt("division_id")).append(",")
                    .append("\"name\":\"").append(rs.getString("division_name")).append("\"")
                    .append("},");
            }

            if (json.charAt(json.length() - 1) == ',') {
                json.deleteCharAt(json.length() - 1);
            }
            json.append("]");

            res.getWriter().write(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().write("[]");
        }
    }
}
