package com.auth;

import com.db.DBUtil;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ViewConcessionRequests")
public class ViewConcessionRequestsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Map<String, String>> list = new ArrayList<>();

        String sql =
            "SELECT concession_id, student_id, from_station, to_station, duration, status " +
            "FROM railway_concessions WHERE status='PENDING'";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, String> row = new HashMap<>();
                row.put("concession_id", rs.getString("concession_id"));
                row.put("student_id", rs.getString("student_id"));
                row.put("from_station", rs.getString("from_station"));
                row.put("to_station", rs.getString("to_station"));
                row.put("duration", rs.getString("duration"));
                row.put("status", rs.getString("status"));
                list.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // 🔴 MOST IMPORTANT LINE (many people miss this)
        request.setAttribute("requests", list);

        request.getRequestDispatcher("admin_concession_requests.jsp")
               .forward(request, response);
    }
}

