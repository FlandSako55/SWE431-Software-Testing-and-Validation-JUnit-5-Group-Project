package com.registration;

import com.registration.model.Course;
import com.registration.model.EnrollmentStatus;
import com.registration.model.Student;
import com.registration.service.WaitlistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaitlistServiceTest {
    private WaitlistService service;
    private Course fullCourse;
    private Student enrolledStudent;
    private Student ali;
    private Student ayse;
    private Student mehmet;

    @BeforeEach
    void setUp() {
        service = new WaitlistService();
        fullCourse = new Course("SWE431", "Software Testing", 3, 1);
        enrolledStudent = new Student("202400001", "Deniz", true, 30);
        fullCourse.addEnrolledStudent(enrolledStudent);
        enrolledStudent.enrollInCourse("SWE431");

        ali = new Student("202412345", "Ali", true, 30);
        ayse = new Student("202412346", "Ayse", true, 30);
        mehmet = new Student("202412347", "Mehmet", true, 30);
    }

    @Test
    void facadeProvidesService() {
        assertNotNull(new RegistrationSystem().getWaitlistService());
    }

    @Test
    void addsStudentToWaitlistWhenCourseIsFull() {
        assertEquals(EnrollmentStatus.WAITLISTED, service.addToWaitlist(ali, fullCourse));
        assertEquals(1, fullCourse.getWaitlist().size());
        assertTrue(fullCourse.isWaitlisted(ali.getStudentId()));
        assertFalse(ali.getEnrolledCourses().contains("SWE431"));
        assertTrue(ali.getEnrolledCourses().isEmpty());
    }

    @Test
    void rejectsAddToWaitlistWhenCourseHasCapacity() {
        Course openCourse = new Course("CS101", "Intro to CS", 3, 2);

        assertEquals(EnrollmentStatus.REJECTED, service.addToWaitlist(ali, openCourse));
        assertTrue(openCourse.getWaitlist().isEmpty());
        assertFalse(ali.getEnrolledCourses().contains("CS101"));
    }

    @Test
    void rejectsAddToWaitlistWhenStudentAlreadyEnrolledById() {
        Student duplicateAli = new Student(enrolledStudent.getStudentId(), "Deniz", true, 30);

        assertEquals(EnrollmentStatus.REJECTED, service.addToWaitlist(duplicateAli, fullCourse));
        assertTrue(fullCourse.getWaitlist().isEmpty());
        assertEquals(1, fullCourse.getEnrolledStudents().size());
    }

    @Test
    void rejectsAddToWaitlistWhenStudentAlreadyWaitlistedById() {
        service.addToWaitlist(ali, fullCourse);
        Student duplicateAli = new Student(ali.getStudentId(), "Ali", true, 30);

        assertEquals(EnrollmentStatus.REJECTED, service.addToWaitlist(duplicateAli, fullCourse));
        assertEquals(1, fullCourse.getWaitlist().size());
    }

    @Test
    void preservesFifoOrderWhenAddingMultipleStudents() {
        assertEquals(EnrollmentStatus.WAITLISTED, service.addToWaitlist(ali, fullCourse));
        assertEquals(EnrollmentStatus.WAITLISTED, service.addToWaitlist(ayse, fullCourse));
        assertEquals(EnrollmentStatus.WAITLISTED, service.addToWaitlist(mehmet, fullCourse));

        assertEquals(3, fullCourse.getWaitlist().size());
        assertSame(ali, fullCourse.pollWaitlist());
        assertSame(ayse, fullCourse.pollWaitlist());
        assertSame(mehmet, fullCourse.pollWaitlist());
    }

    @Test
    void promoteReturnsNullWithoutTouchingQueueWhenNoCapacity() {
        fullCourse.addToWaitlist(ali);

        assertNull(service.promoteNextStudent(fullCourse, s -> true));
        assertEquals(1, fullCourse.getWaitlist().size());
        assertTrue(fullCourse.isWaitlisted(ali.getStudentId()));
    }

    @Test
    void promoteReturnsNullWhenWaitlistIsEmpty() {
        Course openCourse = new Course("SWE431", "Software Testing", 3, 2);

        assertNull(service.promoteNextStudent(openCourse, s -> true));
        assertTrue(openCourse.getEnrolledStudents().isEmpty());
    }

    @Test
    void promoteEnrollsFirstEligibleCandidateAndUpdatesBothRecords() {
        Course openCourse = new Course("SWE431", "Software Testing", 3, 2);
        openCourse.addToWaitlist(ali);
        openCourse.addToWaitlist(ayse);

        Student promoted = service.promoteNextStudent(openCourse, s -> true);

        assertSame(ali, promoted);
        assertTrue(openCourse.isEnrolled(ali.getStudentId()));
        assertTrue(ali.getEnrolledCourses().contains("SWE431"));
        assertEquals(1, openCourse.getWaitlist().size());
        assertTrue(openCourse.isWaitlisted(ayse.getStudentId()));
    }

    @Test
    void promoteSkipsIneligibleCandidateAndPromotesNext() {
        Course openCourse = new Course("SWE431", "Software Testing", 3, 2);
        openCourse.addToWaitlist(ali);
        openCourse.addToWaitlist(ayse);

        Student promoted = service.promoteNextStudent(openCourse, s -> s == ayse);

        assertSame(ayse, promoted);
        assertFalse(openCourse.isEnrolled(ali.getStudentId()));
        assertFalse(openCourse.isWaitlisted(ali.getStudentId()));
        assertTrue(openCourse.isEnrolled(ayse.getStudentId()));
        assertTrue(ayse.getEnrolledCourses().contains("SWE431"));
        assertTrue(openCourse.getWaitlist().isEmpty());
    }

    @Test
    void promoteSkipsAlreadyEnrolledCandidateById() {
        Course openCourse = new Course("SWE431", "Software Testing", 3, 2);
        openCourse.addEnrolledStudent(enrolledStudent);
        Student duplicateEnrolled = new Student(enrolledStudent.getStudentId(), "Deniz", true, 30);
        openCourse.addToWaitlist(duplicateEnrolled);
        openCourse.addToWaitlist(ali);

        Student promoted = service.promoteNextStudent(openCourse, s -> true);

        assertSame(ali, promoted);
        assertEquals(2, openCourse.getEnrolledStudents().size());
        assertTrue(openCourse.isEnrolled(ali.getStudentId()));
        assertTrue(ali.getEnrolledCourses().contains("SWE431"));
        assertTrue(openCourse.getWaitlist().isEmpty());
    }

    @Test
    void promoteReturnsNullAndEmptiesQueueWhenNoEligibleCandidate() {
        Course openCourse = new Course("SWE431", "Software Testing", 3, 2);
        openCourse.addToWaitlist(ali);
        openCourse.addToWaitlist(ayse);

        assertNull(service.promoteNextStudent(openCourse, s -> false));
        assertTrue(openCourse.getWaitlist().isEmpty());
        assertTrue(openCourse.getEnrolledStudents().isEmpty());
    }

    @Test
    void throwsForNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> service.addToWaitlist(null, fullCourse));
        assertThrows(IllegalArgumentException.class, () -> service.addToWaitlist(ali, null));
        assertThrows(IllegalArgumentException.class, () -> service.promoteNextStudent(null, s -> true));
        assertThrows(IllegalArgumentException.class, () -> service.promoteNextStudent(fullCourse, null));
    }
}
