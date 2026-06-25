package com.dao;

import com.db.DBUtil;
import java.sql.*;
import java.util.*;
import com.model.TodayLecture;

public class TeacherDashboardDAO {

    /* 1. Total classes teacher teaches */
    public int getTotalClasses(int teacherId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT class_id, division_id) FROM assignments WHERE uploaded_by_teacher_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /* 2. Total students under teacher */
    public int getTotalStudents(int teacherId) throws SQLException {
        String sql =
            "SELECT COUNT(DISTINCT s.student_id) " +
            "FROM students s " +
            "JOIN assignments a ON s.class_id=a.class_id AND s.division_id=a.division_id " +
            "WHERE a.uploaded_by_teacher_id=?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /* 3. Pending grading */
    public int getPendingGrading(int teacherId) throws SQLException {
        String sql =
            "SELECT COUNT(*) FROM submissions sub " +
            "JOIN assignments a ON sub.assignment_id=a.assignment_id " +
            "WHERE a.uploaded_by_teacher_id=? AND sub.grade IS NULL";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /* 4. Late submissions */
    public int getLateSubmissions(int teacherId) throws SQLException {
        String sql =
            "SELECT COUNT(*) FROM submissions sub " +
            "JOIN assignments a ON sub.assignment_id=a.assignment_id " +
            "WHERE a.uploaded_by_teacher_id=? AND sub.submitted_on > a.due_date";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
    
  public List<TodayLecture> getTodayLectures(int teacherId) throws Exception {

    List<TodayLecture> list = new ArrayList<>();

    String sql =
        "SELECT ls.schedule_id, c.class_name, d.division_name, s.subject_name, " +
        "ls.start_time, ls.status " +
        "FROM lecture_schedule ls " +
        "JOIN classes c ON ls.class_id = c.class_id " +
        "JOIN divisions d ON ls.division_id = d.division_id " +
        "JOIN subjects s ON ls.subject_id = s.subject_id " +
        "WHERE ls.teacher_id = ? " +
        "AND ls.lecture_date = CURDATE() " +
        "AND ls.status = 'ACTIVE' " +
        "ORDER BY ls.start_time";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, teacherId);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            TodayLecture t = new TodayLecture();

            t.setScheduleId(rs.getInt("schedule_id"));   // 🔥 NOW WORKS
            t.setClassName(rs.getString("class_name"));
            t.setDivisionName(rs.getString("division_name"));
            t.setSubjectName(rs.getString("subject_name"));
            t.setLectureTime(rs.getString("start_time"));
            t.setStatus(rs.getString("status"));

            list.add(t);
        }
    }

    return list;
}

  public ResultSet getLectureById(Connection con, int scheduleId) throws SQLException {

    String sql =
    "SELECT lecture_date, start_time, class_id, division_id, " +
    "subject_id, total_periods " +
    "FROM lecture_schedule " +
    "WHERE schedule_id = ?";


    PreparedStatement ps = con.prepareStatement(sql);
    ps.setInt(1, scheduleId);
    return ps.executeQuery();
}


}
