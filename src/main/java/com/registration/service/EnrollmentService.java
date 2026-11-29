package com.registration.service;

import com.registration.model.Course;
import com.registration.model.EnrollmentStatus;
import com.registration.model.Student;

public class EnrollmentService {
    /**
     * Kayıtlı öğrenci sayısının dersin kontenjanından az olup olmadığını kontrol eder.
     *
     * @param course kontenjanı kontrol edilen ders
     * @return en az bir boş yer olup olmadığı
     * @throws IllegalArgumentException ders null ise
     */
    public boolean hasCapacity(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is required");
        }
        return course.getEnrolledStudents().size() < course.getCapacity();
    }

    /**
     * Boş kontenjan varsa bilgileri doğrulanmış ve uygun bulunan öğrenciyi derse kaydeder.
     * Tekrar kayıtları öğrenci numarasıyla kontrol eder ve başarılı olursa her iki kaydı günceller.
     *
     * @param student kayıt isteğinde bulunan öğrenci
     * @param course kayıt istenen ders
     * @return başarılıysa {@code ENROLLED}; dolu veya tekrar kayıt durumunda {@code REJECTED}
     * @throws IllegalArgumentException argümanlardan biri null ise
     */
    public EnrollmentStatus enroll(Student student, Course course) {
        if (student == null || course == null) {
            throw new IllegalArgumentException("Student and course are required");
        }

        // Student nesneleri farklı olsa da aynı öğrenci numarası aynı kişiyi belirtir.
        String studentId = student.getStudentId();
        if (!hasCapacity(course)
                || course.isEnrolled(studentId)
                || course.isWaitlisted(studentId)) {
            return EnrollmentStatus.REJECTED;
        }

        // Başarılı kayıt için ders ve öğrenci tarafındaki listeleri birlikte güncelle.
        course.addEnrolledStudent(student);
        student.enrollInCourse(course.getCourseCode());
        return EnrollmentStatus.ENROLLED;
    }
}