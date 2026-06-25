package com.dao;

import com.db.DBUtil;
import java.sql.*;
import java.util.*;
import com.model.Notification;

public class NotificationDAO {

    // 🔹 COLUMN CONSTANTS (NO LOGIC CHANGE)
    private static final String COL_ID = "notification_id";
    private static final String COL_TITLE = "title";
    private static final String COL_MESSAGE = "message";
    private static final String COL_CREATED = "created_at";
    private static final String COL_READ = "is_read";

    // ✅ CHECK DUPLICATE NOTIFICATION (NO CHANGE)
    public boolean isNotificationAlreadySent(int userId, String role, String title) {

        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id=? AND user_role=? AND title=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, role);
            ps.setString(3, title);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ✅ ADD NOTIFICATION (NO CHANGE)
    public void addNotification(int userId, String role, String title, String message) {

        String sql = "INSERT INTO notifications (user_id, user_role, title, message) VALUES (?, ?, ?, ?)";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, role);
            ps.setString(3, title);
            ps.setString(4, message);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ FETCH NOTIFICATIONS FOR UI (NO LOGIC CHANGE)
    public List<Map<String, String>> getNotifications(int userId, String role) {

        List<Map<String, String>> list = new ArrayList<>();

        String sql =
                "SELECT notification_id, title, message, created_at, is_read " +
                "FROM notifications WHERE user_id=? AND user_role=? " +
                "ORDER BY created_at DESC";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, role);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Map<String, String> map = new HashMap<>();

                    map.put(COL_ID, rs.getString(COL_ID));
                    map.put(COL_TITLE, rs.getString(COL_TITLE));
                    map.put(COL_MESSAGE, rs.getString(COL_MESSAGE));
                    map.put(COL_CREATED, rs.getString(COL_CREATED));
                    map.put(COL_READ, rs.getString(COL_READ));

                    list.add(map);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ✅ MARK NOTIFICATION AS READ (NO CHANGE)
    public void markAsRead(int notificationId) {

        String sql = "UPDATE notifications SET is_read=1 WHERE notification_id=?";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ UNREAD COUNT FOR BADGE 🔔 (NO CHANGE)
    public int getUnreadCount(int userId, String role) {

        String sql =
                "SELECT COUNT(*) FROM notifications " +
                "WHERE user_id=? AND user_role=? AND is_read=0";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public Notification getLatestNotification(int userId, String userType) {

    String sql =
    "SELECT * FROM notifications " +
    "WHERE user_id = ? AND user_role = ? " +
    "ORDER BY created_at DESC LIMIT 1";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, userType);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Notification n = new Notification();
            n.setId(rs.getInt("notification_id"));
            n.setTitle(rs.getString("title"));
            n.setMessage(rs.getString("message"));
            n.setCreatedAt(rs.getTimestamp("created_at"));
            return n;
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}

 // FOR ROLE-BASED FETCH (PARENT / STUDENT)
public List<Notification> getNotificationsForUser(int userId, String role) {

    List<Notification> list = new ArrayList<>();

    String sql =
        "SELECT * FROM notifications " +
        "WHERE user_id = ? AND user_role = ? " +    
        "ORDER BY created_at DESC";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, role);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Notification n = new Notification();
            n.setId(rs.getInt("notification_id"));
            n.setTitle(rs.getString("title"));
            n.setMessage(rs.getString("message"));
            n.setRead(rs.getBoolean("is_read"));
            n.setCreatedAt(rs.getTimestamp("created_at"));
            list.add(n);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

// MARK ALL NOTIFICATIONS AS READ FOR USER + ROLE
public void markAllAsRead(int userId, String role) {

    String sql = "UPDATE notifications SET is_read = 1 WHERE user_id = ? AND user_role = ?";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setString(2, role);
        ps.executeUpdate();

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public static List<Notification> getParentNotifications(int parentUserId) {

    List<Notification> list = new ArrayList<>();

    String sql =
        "SELECT n.notification_id, n.title, n.message, n.created_at " +
        "FROM notifications n " +
        "JOIN students s ON n.user_id = s.user_id " +
        "JOIN parents p ON p.student_id = s.student_id " +
        "WHERE p.user_id = ? " +
        "ORDER BY n.created_at DESC";

    try (Connection con = DBUtil.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, parentUserId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Notification n = new Notification();
            n.setId(rs.getInt("notification_id"));
            n.setTitle(rs.getString("title"));
            n.setMessage(rs.getString("message"));
            n.setCreatedAt(rs.getTimestamp("created_at"));
            list.add(n);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}



}
