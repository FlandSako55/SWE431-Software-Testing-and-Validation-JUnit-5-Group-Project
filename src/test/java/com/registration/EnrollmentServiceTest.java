package com.registration;

import com.registration.model.Course;
import com.registration.model.EnrollmentStatus;
import com.registration.model.Student;
import com.registration.service.EnrollmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnrollmentServiceTest {
    private EnrollmentService service;
    private Course course;
    private Student ali;

    @BeforeEach
    void setUp() {
        service = new EnrollmentService();
        course = new Course("SWE431", "Software Testing", 3, 2);
        ali = new Student("202412345", "Ali", true, 30);
    }

    @Test
    void facadeProvidesService() {
        assertNotNull(new RegistrationSystem().getEnrollmentService());
    }

    // Kontenjan 2 iken max-1, max ve max+1 kayıt sayılarını kontrol eder.
    @ParameterizedTest
    @CsvSource({
            "1, true",
            "2, false",
            "3, false"
    })
    void checksCapacityAtBoundaryCounts(int enrolledCount, boolean expectedCapacity) {
        Course boundaryCourse = new Course("SWE431", "Software Testing", 3, 2);
        for (int index = 1; index <= enrolledCount; index++) {
            boundaryCourse.addEnrolledStudent(
                    new Student("20240000" + index, "Student " + index, true, 30));
        }

        assertEquals(expectedCapacity, service.hasCapacity(boundaryCourse));
    }

    @Test
    void zeroCapacityCourseHasNoCapacity() {
        Course zeroCapacityCourse = new Course("SWE431", "Software Testing", 3, 0);

        assertFalse(service.hasCapacity(zeroCapacityCourse));
    }

    @Test
    void enrollsStudentAndUpdatesCourseAndStudent() {
        Student existingStudent = new Student("202400001", "Ayse", true, 30);
        course.addEnrolledStudent(existingStudent);
        existingStudent.enrollInCourse(course.getCourseCode());

        assertEquals(EnrollmentStatus.ENROLLED, service.enroll(ali, course));
        // Kayıt hem dersin listesinde hem öğrencinin derslerinde bulunmalı.
        assertTrue(course.isEnrolled(ali.getStudentId()));
        assertTrue(ali.getEnrolledCourses().contains(course.getCourseCode()));
        assertEquals(2, course.getEnrolledStudents().size());
    }

    @Test
    void rejectsEnrollmentWhenCourseIsFullWithoutChanges() {
        for (int index = 1; index <= course.getCapacity(); index++) {
            Student enrolledStudent =
                    new Student("20240000" + index, "Student " + index, true, 30);
            course.addEnrolledStudent(enrolledStudent);
            enrolledStudent.enrollInCourse(course.getCourseCode());
        }

        assertEquals(EnrollmentStatus.REJECTED, service.enroll(ali, course));
        assertEquals(course.getCapacity(), course.getEnrolledStudents().size());
        assertTrue(ali.getEnrolledCourses().isEmpty());
    }

    @Test
    void rejectsStudentAlreadyEnrolledByIdWithoutChanges() {
        Student enrolledStudent = new Student(ali.getStudentId(), "Ali", true, 30);
        course.addEnrolledStudent(enrolledStudent);
        enrolledStudent.enrollInCourse(course.getCourseCode());
        ali.enrollInCourse("CS101");

        assertEquals(EnrollmentStatus.REJECTED, service.enroll(ali, course));
        assertEquals(1, course.getEnrolledStudents().size());
        assertTrue(course.isEnrolled(ali.getStudentId()));
        assertEquals(1, ali.getEnrolledCourses().size());
        assertTrue(ali.getEnrolledCourses().contains("CS101"));
    }

    @Test
    void rejectsStudentAlreadyWaitlistedByIdWithoutChanges() {
        Student waitlistedStudent = new Student(ali.getStudentId(), "Ali", true, 30);
        course.addToWaitlist(waitlistedStudent);
        ali.enrollInCourse("CS101");

        assertEquals(EnrollmentStatus.REJECTED, service.enroll(ali, course));
        assertTrue(course.getEnrolledStudents().isEmpty());
        assertEquals(1, course.getWaitlist().size());
        assertTrue(course.isWaitlisted(ali.getStudentId()));
        assertEquals(1, ali.getEnrolledCourses().size());
        assertTrue(ali.getEnrolledCourses().contains("CS101"));
    }

    @Test
    void throwsForNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> service.hasCapacity(null));
        assertThrows(IllegalArgumentException.class, () -> service.enroll(null, course));
        assertThrows(IllegalArgumentException.class, () -> service.enroll(ali, null));
    }
}