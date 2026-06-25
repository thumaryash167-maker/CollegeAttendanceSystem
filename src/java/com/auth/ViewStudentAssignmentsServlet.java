package com.auth;

import com.dao.AssignmentDAO;
import com.dao.NotificationDAO;
import com.model.StudentAssignmentView;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import javax.servlet.RequestDispatcher;

@WebServlet("/ViewStudentAssignments")
public class ViewStudentAssignmentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private AssignmentDAO assignmentDAO = new AssignmentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ---------- DEBUG: show deployed webapp root files ----------
        java.util.Set<String> paths = request.getServletContext().getResourcePaths("/");
        System.out.println("[DEPLOYED FILES AT ROOT]:");
        if (paths != null) {
            for (String p : paths) System.out.println("  " + p);
        } else {
            System.out.println("  (no paths returned)");
        }
        System.out.println("[CONTEXT PATH] " + request.getContextPath());
        // ---------------------------------------------------------

        HttpSession session = request.getSession(false);
        System.out.println("[ViewStudentAssignments] session=" + session);

        if (session == null) {
            // Absolute redirect with context path
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        Object roleObj = session.getAttribute("role");
        String role = roleObj == null ? null : roleObj.toString();
        System.out.println("[ViewStudentAssignments] role=" + role);

        // Case-insensitive check to avoid minor mismatches
        if (role == null || !"STUDENT".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        Integer studentId  = toInteger(session.getAttribute("studentId"));
        Integer classId    = toInteger(session.getAttribute("classId"));
        Integer divisionId = toInteger(session.getAttribute("divisionId"));

        System.out.println("[ViewStudentAssignments] studentId=" + studentId + ", classId=" + classId + ", divisionId=" + divisionId);

        if (studentId == null || classId == null || divisionId == null) {
            // Redirect to logout (absolute with context path)
            response.sendRedirect(request.getContextPath() + "/Logout?error=SessionDataMissing");
            return;
        }

        try {
            List<StudentAssignmentView> assignmentList =
                    assignmentDAO.getAssignmentsForStudent(studentId, classId, divisionId);
            com.dao.StudentDAO sdao = new com.dao.StudentDAO();
String studentEmail = sdao.getStudentEmail(studentId);

java.time.LocalDate today = java.time.LocalDate.now();

for(StudentAssignmentView a : assignmentList){

    java.time.LocalDate due =
            java.time.LocalDate.parse(a.getDueDate());

    long days = java.time.temporal.ChronoUnit.DAYS.between(today, due);

    if(days <= 2 && days >= 0 && "Pending".equalsIgnoreCase(a.getStatus())){

        String subject = "Assignment Submission Reminder";

        String message =
        "Dear Student,\n\n" +
        "This is a reminder that the following assignment deadline is approaching.\n\n" +
        "Assignment Title : " + a.getTitle() + "\n" +
        "Due Date : " + a.getDueDate() + "\n\n" +
        "Kindly submit your assignment on time to avoid late penalties.\n\n" +
        "Regards,\nAcademic Administration\nCollege ERP System";

        try{
            com.util.EmailUtil.sendEmail(studentEmail, subject, message);
            System.out.println("Reminder mail sent");
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}

            request.setAttribute("assignmentList", assignmentList);
            
            NotificationDAO notificationDAO = new NotificationDAO();
int userId = (int) session.getAttribute("userId");

int unreadNotifications =
        notificationDAO.getUnreadCount(userId, "STUDENT");

request.setAttribute("notificationCount", unreadNotifications);

            // IMPORTANT: use absolute path from webapp root (leading slash)
            // Adjust this path if your JSP is under a folder, e.g. "/views/ViewStudentAssignments.jsp"
            String jspPath = "/ViewStudentAssignments.jsp";
            System.out.println("[ViewStudentAssignments] forwarding to " + jspPath);
            RequestDispatcher rd = request.getRequestDispatcher(jspPath);
            rd.forward(request, response);

        } catch (Exception e) {
            System.err.println("[ViewStudentAssignments] exception while loading assignments");
            e.printStackTrace();
            request.setAttribute("errorMessage", "Error loading assignments. Check server logs.");
            RequestDispatcher rd = request.getRequestDispatcher("/student.jsp"); // absolute path recommended
            rd.forward(request, response);
        }
    }
    


    // Helper: accept Integer or String session attributes
    private Integer toInteger(Object o) {
        if (o == null) return null;
        if (o instanceof Integer) return (Integer) o;
        try {
            return Integer.parseInt(o.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}