package com.model;

import java.sql.Timestamp;

public class FeeReceipt {

    private String studentName;
    private String rollNo;
    private String className;
    private String divisionName;
    private String academicYear;
    private String receiptNo;
    private Timestamp paymentDate;
    private int totalAmount;

    // Fee breakup (simple static split for now)
    private int tuitionFee;
    private int libraryFee;
    private int labFee;
    private int examFee;

    // ===== GETTERS & SETTERS =====

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getDivisionName() { return divisionName; }
    public void setDivisionName(String divisionName) { this.divisionName = divisionName; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }

    public int getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(int tuitionFee) { this.tuitionFee = tuitionFee; }

    public int getLibraryFee() { return libraryFee; }
    public void setLibraryFee(int libraryFee) { this.libraryFee = libraryFee; }

    public int getLabFee() { return labFee; }
    public void setLabFee(int labFee) { this.labFee = labFee; }

    public int getExamFee() { return examFee; }
    public void setExamFee(int examFee) { this.examFee = examFee; }
}
