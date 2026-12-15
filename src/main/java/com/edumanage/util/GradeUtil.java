package com.edumanage.util;

import com.edumanage.model.Mark;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Calculates percentage scores, letter grades, and 4.0-scale GPA consistently.
 */
public final class GradeUtil {

    private GradeUtil() {
    }

    /**
     * Computes percentage rounded to 2 decimal places.
     */
    public static BigDecimal calculatePercentage(BigDecimal obtained, BigDecimal max) {
        if (obtained == null || max == null || max.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Max marks must be positive.");
        }
        return obtained.multiply(BigDecimal.valueOf(100))
                .divide(max, 2, RoundingMode.HALF_UP);
    }

    /**
     * Maps a percentage score to an academic letter grade.
     */
    public static String calculateGrade(BigDecimal percentage) {
        double pct = percentage.doubleValue();
        if (pct >= 90.0) return "A+";
        if (pct >= 80.0) return "A";
        if (pct >= 75.0) return "B+";
        if (pct >= 70.0) return "B";
        if (pct >= 65.0) return "C+";
        if (pct >= 60.0) return "C";
        if (pct >= 50.0) return "D";
        return "F";
    }

    /**
     * Maps a letter grade to a 4.0 GPA scale point.
     */
    public static double calculateGradePoint(String grade) {
        if (grade == null) return 0.0;
        return switch (grade.trim().toUpperCase()) {
            case "A+" -> 4.0;
            case "A" -> 3.7;
            case "B+" -> 3.3;
            case "B" -> 3.0;
            case "C+" -> 2.5;
            case "C" -> 2.0;
            case "D" -> 1.0;
            default -> 0.0;
        };
    }

    /**
     * Computes mean GPA (4.0 scale) across a student's recorded marks.
     */
    public static double calculateGpa(List<Mark> marks) {
        if (marks == null || marks.isEmpty()) {
            return 0.0;
        }
        double totalPoints = 0.0;
        for (Mark m : marks) {
            totalPoints += calculateGradePoint(m.getGrade());
        }
        return Math.round((totalPoints / marks.size()) * 100.0) / 100.0;
    }
}
