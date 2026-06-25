package com.model; // ⬅️ CRITICAL: This must match the directory name exactly!

public class StudentAssignmentView {
    private int assignmentId;
    private String title;
    private String subjectName;
    private String dueDate;
    private String teacherFilePath; // Path to the file uploaded by the teacher
    
    // Submission specific fields
    private String status; // "Pending", "Submitted", "Graded"
    private String grade;
    private String submissionFilePath; // Path to the file uploaded by the student
    private boolean late;

    public StudentAssignmentView(int assignmentId, String title, String subjectName, String dueDate) {
        this.assignmentId = assignmentId;
        this.title = title;
        this.subjectName = subjectName;
        this.dueDate = dueDate;
        this.status = "Pending"; // Default status
        this.grade = null;
    }

    // --- Getters ---
    public int getAssignmentId() { return assignmentId; }
    public String getTitle() { return title; }
    public String getSubjectName() { return subjectName; }
    public String getDueDate() { return dueDate; }
    public String getTeacherFilePath() { return teacherFilePath; }
    public String getStatus() { return status; }
    public String getGrade() { return grade; }
    public String getSubmissionFilePath() { return submissionFilePath; }
    public boolean isLate() {
    return late;
}

    // --- Setters ---
    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }
    public void setTitle(String title) { this.title = title; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setTeacherFilePath(String teacherFilePath) { this.teacherFilePath = teacherFilePath; }
    public void setStatus(String status) { this.status = status; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setSubmissionFilePath(String submissionFilePath) { this.submissionFilePath = submissionFilePath; }
    public void setLate(boolean late) {
    this.late = late;
}
}