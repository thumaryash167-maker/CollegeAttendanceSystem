package com.model;

public class TodayLecture {
    
    private int scheduleId;
    private String className;
    private String divisionName;
    private String subjectName;
    private String lectureTime;
    private String status;

    // Getters & Setters
    public int getScheduleId() {
        return scheduleId;
    }
    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getDivisionName() { return divisionName; }
    public void setDivisionName(String divisionName) { this.divisionName = divisionName; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getLectureTime() { return lectureTime; }
    public void setLectureTime(String lectureTime) { this.lectureTime = lectureTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
