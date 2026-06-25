package com.util;

public class AttendanceRiskUtil {

    public static String getRisk(int percent) {
        if (percent >= 75) return "LOW";
        if (percent >= 60) return "MEDIUM";
        return "HIGH";
    }
}
