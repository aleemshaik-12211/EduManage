package com.edumanage.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates percentage scores and academic letter grades consistently.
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
}
