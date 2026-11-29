package com.registration;

import com.registration.model.Course;
import com.registration.model.EnrollmentStatus;
import com.registration.model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationSystemTest {
    private RegistrationSystem system;
    private Course course;
    private Student ali;
    private Student ayse;

    @BeforeEach
    void setUp() {
        system = new RegistrationSystem();
        course = new Course("SWE431", "Software Testing", 3, 1);
        ali = new Student("202412345", "Ali", true, 30);
        ayse = new Student("202412346", "Ayse", true, 30);
    }

    @Test
    void registersEligibleStudentWhenCourseHasCapacity() {
        assertEquals(EnrollmentStatus.ENROLLED, system.register(ali, course, 12));
        assertTrue(course.isEnrolled(ali.getStudentId()));
        assertTrue(ali.getEnrolledCourses().contains("SWE431"));
        assertTrue(course.getWaitlist().isEmpty());
    }

    @Test
    void waitlistsSecondStudentWhenCourseIsFull() {
        assertEquals(EnrollmentStatus.ENROLLED, system.register(ali, course, 12));
        assertEquals(EnrollmentStatus.WAITLISTED, system.register(ayse, course, 12));

        assertEquals(1, course.getEnrolledStudents().size());
        assertEquals(1, course.getWaitlist().size());
        assertTrue(course.isWaitlisted(ayse.getStudentId()));
        assertFalse(ayse.getEnrolledCourses().contains("SWE431"));
    }

    @Test
    void rejectsInvalidStudentIdAndInvalidCourseCode() {
        Student invalidIdStudent = new Student("12345", "Veli", true, 30);
        assertEquals(EnrollmentStatus.REJECTED, system.register(invalidIdStudent, course, 0));
        assertTrue(course.getEnrolledStudents().isEmpty());
        assertTrue(course.getWaitlist().isEmpty());

        Course invalidCodeCourse = new Course("swe431", "Invalid", 3, 1);
        assertEquals(EnrollmentStatus.REJECTED, system.register(ali, invalidCodeCourse, 0));
        assertTrue(invalidCodeCourse.getEnrolledStudents().isEmpty());
        assertTrue(ali.getEnrolledCourses().isEmpty());
    }

    @Test
    void rejectsInactiveMissingPrerequisiteAndOverCreditLimit() {
        Student inactive = new Student("202400001", "Can", false, 30);
        assertEquals(EnrollmentStatus.REJECTED, system.register(inactive, course, 0));
        assertTrue(course.getEnrolledStudents().isEmpty());

        Course prereqCourse = new Course("SWE432", "Advanced Testing", 3, 2);
        prereqCourse.addPrerequisite("SWE301");
        assertEquals(EnrollmentStatus.REJECTED, system.register(ali, prereqCourse, 0));
        assertTrue(prereqCourse.getEnrolledStudents().isEmpty());

        assertEquals(EnrollmentStatus.REJECTED, system.register(ali, course, 28));
        assertTrue(course.getEnrolledStudents().isEmpty());
    }

    @Test
    void rejectsDuplicateRegistrationForSameStudent() {
        assertEquals(EnrollmentStatus.ENROLLED, system.register(ali, course, 0));
        assertEquals(EnrollmentStatus.REJECTED, system.register(ali, course, 3));

        assertEquals(1, course.getEnrolledStudents().size());
        assertTrue(course.getWaitlist().isEmpty());
        assertEquals(1, ali.getEnrolledCourses().size());
    }

    @Test
    void fullFlowRegisterWaitlistWithdrawAndPromote() {
        assertEquals(EnrollmentStatus.ENROLLED, system.register(ali, course, 0));
        assertEquals(EnrollmentStatus.WAITLISTED, system.register(ayse, course, 0));

        assertTrue(system.withdraw(ali, course));
        assertFalse(course.isEnrolled(ali.getStudentId()));
        assertFalse(ali.getEnrolledCourses().contains("SWE431"));
        assertTrue(course.isWaitlisted(ayse.getStudentId()));

        Student promoted = system.promoteNextStudent(course, s -> 0);
        assertSame(ayse, promoted);
        assertTrue(course.isEnrolled(ayse.getStudentId()));
        assertTrue(ayse.getEnrolledCourses().contains("SWE431"));
        assertTrue(course.getWaitlist().isEmpty());
    }

    @Test
    void promoteNextStudentUsesCreditLookupToSkipIneligibleCandidate() {
        Student mehmet = new Student("202412347", "Mehmet", true, 30);
        assertEquals(EnrollmentStatus.ENROLLED, system.register(ali, course, 0));
        assertEquals(EnrollmentStatus.WAITLISTED, system.register(ayse, course, 0));
        assertEquals(EnrollmentStatus.WAITLISTED, system.register(mehmet, course, 0));
        assertTrue(system.withdraw(ali, course));

        // Ayse has 29 credits (29 + 3 > 30 -> ineligible), Mehmet has 15 credits (15 + 3 <= 30 -> eligible)
        Student promoted = system.promoteNextStudent(course, s -> s == ayse ? 29 : 15);

        assertSame(mehmet, promoted);
        assertFalse(course.isEnrolled(ayse.getStudentId()));
        assertFalse(course.isWaitlisted(ayse.getStudentId()));
        assertTrue(course.isEnrolled(mehmet.getStudentId()));
        assertTrue(mehmet.getEnrolledCourses().contains("SWE431"));
        assertTrue(course.getWaitlist().isEmpty());
        assertNull(system.promoteNextStudent(course, s -> 0));
    }

    @Test
    void throwsForNullOrNegativeArguments() {
        assertThrows(IllegalArgumentException.class, () -> system.register(null, course, 0));
        assertThrows(IllegalArgumentException.class, () -> system.register(ali, null, 0));
        assertThrows(IllegalArgumentException.class, () -> system.register(ali, course, -1));
        assertThrows(IllegalArgumentException.class, () -> system.promoteNextStudent(null, s -> 0));
        assertThrows(IllegalArgumentException.class, () -> system.promoteNextStudent(course, null));
    }
}
