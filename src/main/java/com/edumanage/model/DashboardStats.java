package com.edumanage.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds aggregated real-time statistics and chart series for the admin dashboard.
 */
public class DashboardStats {
    private int totalStudents;
    private int activeStudents;
    private int totalDepartments;
    private int totalSubjects;
    private double attendanceRate;
    private double averageMarksPercentage;

    private Map<String, Integer> studentsByDepartment = new LinkedHashMap<>();
    private Map<String, Integer> attendanceBreakdown = new LinkedHashMap<>();
    private Map<String, Double> avgMarksByDepartment = new LinkedHashMap<>();
    private Map<String, Integer> gradeDistribution = new LinkedHashMap<>();
    private List<Student> recentStudents = new ArrayList<>();
    private List<StudentAlert> topPerformers = new ArrayList<>();
    private List<StudentAlert> lowAttendanceAlerts = new ArrayList<>();

    public int getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    public int getActiveStudents() {
        return activeStudents;
    }

    public void setActiveStudents(int activeStudents) {
        this.activeStudents = activeStudents;
    }

    public int getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(int totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public int getTotalSubjects() {
        return totalSubjects;
    }

    public void setTotalSubjects(int totalSubjects) {
        this.totalSubjects = totalSubjects;
    }

    public double getAttendanceRate() {
        return attendanceRate;
    }

    public void setAttendanceRate(double attendanceRate) {
        this.attendanceRate = attendanceRate;
    }

    public double getAverageMarksPercentage() {
        return averageMarksPercentage;
    }

    public void setAverageMarksPercentage(double averageMarksPercentage) {
        this.averageMarksPercentage = averageMarksPercentage;
    }

    public Map<String, Integer> getStudentsByDepartment() {
        return studentsByDepartment;
    }

    public void setStudentsByDepartment(Map<String, Integer> studentsByDepartment) {
        this.studentsByDepartment = studentsByDepartment;
    }

    public Map<String, Integer> getAttendanceBreakdown() {
        return attendanceBreakdown;
    }

    public void setAttendanceBreakdown(Map<String, Integer> attendanceBreakdown) {
        this.attendanceBreakdown = attendanceBreakdown;
    }

    public Map<String, Double> getAvgMarksByDepartment() {
        return avgMarksByDepartment;
    }

    public void setAvgMarksByDepartment(Map<String, Double> avgMarksByDepartment) {
        this.avgMarksByDepartment = avgMarksByDepartment;
    }

    public Map<String, Integer> getGradeDistribution() {
        return gradeDistribution;
    }

    public void setGradeDistribution(Map<String, Integer> gradeDistribution) {
        this.gradeDistribution = gradeDistribution;
    }

    public List<Student> getRecentStudents() {
        return recentStudents;
    }

    public void setRecentStudents(List<Student> recentStudents) {
        this.recentStudents = recentStudents;
    }

    public List<StudentAlert> getTopPerformers() {
        return topPerformers;
    }

    public void setTopPerformers(List<StudentAlert> topPerformers) {
        this.topPerformers = topPerformers;
    }

    public List<StudentAlert> getLowAttendanceAlerts() {
        return lowAttendanceAlerts;
    }

    public void setLowAttendanceAlerts(List<StudentAlert> lowAttendanceAlerts) {
        this.lowAttendanceAlerts = lowAttendanceAlerts;
    }
}
