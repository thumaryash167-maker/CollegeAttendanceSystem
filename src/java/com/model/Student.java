package com.model;

public class Student {

    private int studentId;
    private String studentName;
    private String rollNo;
    private String email;
    private String className;
    private String divisionName;
    private String academicYear;
    private String parentName;
    private String parentContact;
    private String profilePhoto;


    // ✅ REQUIRED: No-arg constructor (for DAO)
    public Student() {
    }

    // ✅ Existing constructor (kept as-is)
    public Student(int studentId, String studentName, String rollNo, String email,
                   String className, String divisionName, String academicYear,
                   String parentName, String parentContact) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNo = rollNo;
        this.email = email;
        this.className = className;
        this.divisionName = divisionName;
        this.academicYear = academicYear;
        this.parentName = parentName;
        this.parentContact = parentContact;
    }

    // ================= GETTERS =================

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getEmail() {
        return email;
    }

    public String getClassName() {
        return className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public String getParentName() {
        return parentName;
    }

    public String getParentContact() {
        return parentContact;
    }
    
    public String getProfilePhoto() {
        return profilePhoto;
    }


    // ================= SETTERS (MANDATORY) =================

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public void setParentContact(String parentContact) {
        this.parentContact = parentContact;
    }
    
    public void setProfilePhoto(String profilePhoto) {
        this.profilePhoto = profilePhoto;
    }

    
    // ✅ Constructor for Attendance & Student List screens
public Student(int studentId, String studentName, String rollNo, String email) {
    this.studentId = studentId;
    this.studentName = studentName;
    this.rollNo = rollNo;
    this.email = email;
}

}
