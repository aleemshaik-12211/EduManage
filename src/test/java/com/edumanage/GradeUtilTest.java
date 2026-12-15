package com.edumanage;

import com.edumanage.model.Mark;
import com.edumanage.util.GradeUtil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class GradeUtilTest {

    @Test
    void computesPercentageAndGradesAccurately() {
        BigDecimal pct95 = GradeUtil.calculatePercentage(BigDecimal.valueOf(95), BigDecimal.valueOf(100));
        assertEquals(new BigDecimal("95.00"), pct95);
        assertEquals("A+", GradeUtil.calculateGrade(pct95));

        assertEquals("A", GradeUtil.calculateGrade(new BigDecimal("82.50")));
        assertEquals("B+", GradeUtil.calculateGrade(new BigDecimal("76.00")));
        assertEquals("B", GradeUtil.calculateGrade(new BigDecimal("70.00")));
        assertEquals("C+", GradeUtil.calculateGrade(new BigDecimal("66.00")));
        assertEquals("C", GradeUtil.calculateGrade(new BigDecimal("60.00")));
        assertEquals("D", GradeUtil.calculateGrade(new BigDecimal("50.00")));
        assertEquals("F", GradeUtil.calculateGrade(new BigDecimal("49.99")));
    }

    @Test
    void zeroMaxMarksThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> GradeUtil.calculatePercentage(BigDecimal.TEN, BigDecimal.ZERO));
    }

    @Test
    void computesGpaOnFourPointScale() {
        Mark m1 = new Mark();
        m1.setGrade("A+");
        Mark m2 = new Mark();
        m2.setGrade("B");
        assertEquals(3.5, GradeUtil.calculateGpa(Arrays.asList(m1, m2)));
        assertEquals(0.0, GradeUtil.calculateGpa(Collections.emptyList()));
    }
}
