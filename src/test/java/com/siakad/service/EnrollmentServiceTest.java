package com.siakad.service;

import com.siakad.exception.*;
import com.siakad.model.Course;
import com.siakad.model.Enrollment;
import com.siakad.model.Student;
import com.siakad.repository.CourseRepository;
import com.siakad.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class EnrollmentServiceTest {

    private EnrollmentService enrollmentService;
    private StudentRepository studentRepoStub;
    private CourseRepository courseRepoStub;
    private NotificationService notificationMock;
    private GradeCalculator gradeStub;

    @BeforeEach
    void setUp() {
        studentRepoStub = mock(StudentRepository.class);
        courseRepoStub = mock(CourseRepository.class);
        notificationMock = mock(NotificationService.class);
        gradeStub = mock(GradeCalculator.class);
        enrollmentService = new EnrollmentService(studentRepoStub, courseRepoStub, notificationMock, gradeStub);
    }

    @Test
    void testValidateCreditLimit_WithinLimit_ReturnTrue() {
        Student student = new Student("S001", "Raja", "rajasultan@mail.com", "RKS", 3, 3.0, "ACTIVE");
        when(studentRepoStub.findById("S001")).thenReturn(student);
        when(gradeStub.calculateMaxCredits(3.0)).thenReturn(24);

        boolean result = enrollmentService.validateCreditLimit("S001", 20);
        assertTrue(result);
    }

    @Test
    void testValidateCreditLimit_ExceedsLimit_ReturnFalse() {
        Student student = new Student("S002", "Sultan", "Sultan@mail.com", "RKS", 4, 2.5, "ACTIVE");
        when(studentRepoStub.findById("S002")).thenReturn(student);
        when(gradeStub.calculateMaxCredits(2.5)).thenReturn(21);

        boolean result = enrollmentService.validateCreditLimit("S002", 25);
        assertFalse(result);
    }

    @Test
    void testValidateCreditLimit_StudentNotFound_ThrowsException() {
        when(studentRepoStub.findById("S404")).thenReturn(null);
        assertThrows(StudentNotFoundException.class, () -> enrollmentService.validateCreditLimit("S404", 10));
    }

    @Test
    void testEnrollCourse_Success() {
        Student student = new Student("S001", "Raja", "rajasultan@mail.com", "RKS", 3, 3.0, "ACTIVE");
        Course course = new Course("IF101", "PBO", 3, 40, 10, "Dosen A");

        when(studentRepoStub.findById("S001")).thenReturn(student);
        when(courseRepoStub.findByCourseCode("IF101")).thenReturn(course);
        when(courseRepoStub.isPrerequisiteMet("S001", "IF101")).thenReturn(true);

        Enrollment result = enrollmentService.enrollCourse("S001", "IF101");

        assertEquals("S001", result.getStudentId());
        assertEquals("IF101", result.getCourseCode());
        verify(courseRepoStub).update(any(Course.class));
        verify(notificationMock).sendEmail(eq("rajasultan@mail.com"), anyString(), contains("PBO"));
    }

    @Test
    void testEnrollCourse_StudentNotFound_ThrowsException() {
        when(studentRepoStub.findById("S404")).thenReturn(null);
        assertThrows(StudentNotFoundException.class, () -> enrollmentService.enrollCourse("S404", "IF101"));
    }

    @Test
    void testEnrollCourse_StudentSuspended_ThrowsException() {
        Student s = new Student("S002", "Sultan", "mail@mail.com", "RKS", 2, 3.0, "SUSPENDED");
        when(studentRepoStub.findById("S002")).thenReturn(s);
        assertThrows(EnrollmentException.class, () -> enrollmentService.enrollCourse("S002", "IF101"));
    }

    @Test
    void testEnrollCourse_CourseNotFound_ThrowsException() {
        Student s = new Student("S003", "Bela", "mail@mail.com", "RKS", 2, 3.0, "ACTIVE");
        when(studentRepoStub.findById("S003")).thenReturn(s);
        when(courseRepoStub.findByCourseCode("XX01")).thenReturn(null);
        assertThrows(CourseNotFoundException.class, () -> enrollmentService.enrollCourse("S003", "XX01"));
    }

    @Test
    void testEnrollCourse_CourseFull_ThrowsException() {
        Student s = new Student("S004", "Lala", "mail@mail.com", "RKS", 2, 3.0, "ACTIVE");
        Course c = new Course("IF201", "Jarkom", 3, 1, 1, "Dosen B");
        when(studentRepoStub.findById("S004")).thenReturn(s);
        when(courseRepoStub.findByCourseCode("IF201")).thenReturn(c);
        assertThrows(CourseFullException.class, () -> enrollmentService.enrollCourse("S004", "IF201"));
    }

    @Test
    void testEnrollCourse_PrerequisiteNotMet_ThrowsException() {
        Student s = new Student("S005", "Tia", "mail@mail.com", "RKS", 2, 3.0, "ACTIVE");
        Course c = new Course("IF202", "Algoritma", 3, 50, 20, "Dosen C");
        when(studentRepoStub.findById("S005")).thenReturn(s);
        when(courseRepoStub.findByCourseCode("IF202")).thenReturn(c);
        when(courseRepoStub.isPrerequisiteMet("S005", "IF202")).thenReturn(false);
        assertThrows(PrerequisiteNotMetException.class, () -> enrollmentService.enrollCourse("S005", "IF202"));
    }

    @Test
    void testDropCourse_Success() {
        Student s = new Student("S010", "Nia", "nia@mail.com", "RKS", 4, 3.5, "ACTIVE");
        Course c = new Course("IF303", "KSI", 3, 40, 10, "Dosen D");

        when(studentRepoStub.findById("S010")).thenReturn(s);
        when(courseRepoStub.findByCourseCode("IF303")).thenReturn(c);

        enrollmentService.dropCourse("S010", "IF303");

        verify(courseRepoStub).update(any(Course.class));
        verify(notificationMock).sendEmail(eq("nia@mail.com"), anyString(), contains("KSI"));
    }

    @Test
    void testDropCourse_StudentNotFound_ThrowsException() {
        when(studentRepoStub.findById("S999")).thenReturn(null);
        assertThrows(StudentNotFoundException.class, () -> enrollmentService.dropCourse("S999", "IF303"));
    }

    @Test
    void testDropCourse_CourseNotFound_ThrowsException() {
        Student s = new Student("S100", "Ana", "ana@mail.com", "RKS", 5, 3.5, "ACTIVE");
        when(studentRepoStub.findById("S100")).thenReturn(s);
        when(courseRepoStub.findByCourseCode("IF404")).thenReturn(null);
        assertThrows(CourseNotFoundException.class, () -> enrollmentService.dropCourse("S100", "IF404"));
    }
}
