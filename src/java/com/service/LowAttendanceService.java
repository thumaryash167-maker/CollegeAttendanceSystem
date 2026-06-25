package com.service;

import com.dao.NotificationDAO;
import com.dao.ParentDAO;
import com.dao.StudentAttendanceDAO;
import com.util.LowAttendanceMailUtil;

public class LowAttendanceService {

    public static void processLowAttendance(
            int studentId,
            int studentUserId,
            String studentName,
            int attendancePercentage
    ) {
        System.out.println("LOW ATTENDANCE SERVICE CALLED");
System.out.println("Attendance % = " + attendancePercentage);



        if (attendancePercentage >= 75) {
            return; // No alert needed
        }

        NotificationDAO notificationDAO = new NotificationDAO();

        // 🔒 Prevent duplicate student notification
        boolean alreadySent =
                notificationDAO.isNotificationAlreadySent(
                        studentUserId,
                        "STUDENT",
                        "Low Attendance Alert"
                );

        if (alreadySent) {
            return;
        }

        // 🔔 STUDENT NOTIFICATION
        notificationDAO.addNotification(
                studentUserId,
                "STUDENT",
                "Low Attendance Alert",
                "⚠ Your attendance is below 75%. Please attend classes regularly."
        );

        // 🔔 PARENT NOTIFICATION
        StudentAttendanceDAO attendanceDAO = new StudentAttendanceDAO();
        int parentId = attendanceDAO.getParentIdByStudent(studentId);

        if (parentId > 0) {

            ParentDAO parentDAO = new ParentDAO();
            int parentUserId = parentDAO.getUserIdByParentId(parentId);

            if (parentUserId > 0) {

                notificationDAO.addNotification(
                        parentUserId,
                        "PARENT",
                        "Low Attendance Alert",
                        "Your child's attendance is below 75%. Kindly ensure regular attendance."
                );

                // 📧 SEND EMAIL
                LowAttendanceMailUtil.sendParentLowAttendanceMail(
                        studentId,
                        studentName,
                        attendancePercentage
                );
            }
        }
    }
}
