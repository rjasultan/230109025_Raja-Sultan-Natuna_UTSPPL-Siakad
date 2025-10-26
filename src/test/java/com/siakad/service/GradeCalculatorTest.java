package com.siakad.service;

import com.siakad.model.CourseGrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    @Test
    void testCalculateGPA_NormalCase() {
        List<CourseGrade> grades = new ArrayList<>();
        grades.add(new CourseGrade("IF101", 3, 4.0));
        grades.add(new CourseGrade("IF102", 2, 3.0));

        double gpa = calculator.calculateGPA(grades);
        assertEquals(3.6, gpa, 0.01);
    }

    @Test
    void testCalculateGPA_EmptyList_ReturnZero() {
        List<CourseGrade> grades = new ArrayList<>();
        assertEquals(0.0, calculator.calculateGPA(grades));
    }

    @Test
    void testCalculateGPA_InvalidGradePoint_ThrowsException() {
        List<CourseGrade> grades = new ArrayList<>();
        grades.add(new CourseGrade("IF101", 3, 5.0));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGPA(grades));
    }

    @Test
    void testCalculateGPA_ZeroCredits_ReturnZero() {
        List<CourseGrade> grades = new ArrayList<>();
        grades.add(new CourseGrade("IF101", 0, 4.0));
        assertEquals(0.0, calculator.calculateGPA(grades));
    }

    @Test
    void testDetermineAcademicStatus_Semester1_Active() {
        assertEquals("ACTIVE", calculator.determineAcademicStatus(2.5, 1));
    }

    @Test
    void testDetermineAcademicStatus_Semester1_Probation() {
        assertEquals("PROBATION", calculator.determineAcademicStatus(1.8, 2));
    }

    @Test
    void testDetermineAcademicStatus_Semester3_Probation() {
        assertEquals("PROBATION", calculator.determineAcademicStatus(2.1, 3));
    }

    @Test
    void testDetermineAcademicStatus_Semester3_Suspended() {
        assertEquals("SUSPENDED", calculator.determineAcademicStatus(1.5, 3));
    }

    @Test
    void testDetermineAcademicStatus_Semester5_Active() {
        assertEquals("ACTIVE", calculator.determineAcademicStatus(3.0, 6));
    }

    @Test
    void testDetermineAcademicStatus_InvalidSemester_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.determineAcademicStatus(3.0, 0));
    }

    @Test
    void testDetermineAcademicStatus_InvalidGPA_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.determineAcademicStatus(4.5, 2));
    }

    @Test
    void testCalculateMaxCredits_AllRanges() {
        assertEquals(24, calculator.calculateMaxCredits(3.2));
        assertEquals(21, calculator.calculateMaxCredits(2.7));
        assertEquals(18, calculator.calculateMaxCredits(2.1));
        assertEquals(15, calculator.calculateMaxCredits(1.5));
    }

    @Test
    void testCalculateMaxCredits_Invalid_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateMaxCredits(-1.0));
    }
}
