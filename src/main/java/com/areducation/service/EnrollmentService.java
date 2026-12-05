package com.areducation.service;

import com.areducation.dao.EnrollmentDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.Enrollment;

import java.util.List;

public class EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final CourseService courseService;

    public EnrollmentService() {
        this.enrollmentDAO = new EnrollmentDAO();
        this.courseService = new CourseService();
    }

    public int enroll(int studentId, int courseId)
            throws DatabaseException, ValidationException {

        validateIds(studentId, courseId);

        Course course = courseService.getCourse(courseId);

        if (course == null) {
            throw new ValidationException("Course not found.");
        }

        if (!"PUBLISHED".equalsIgnoreCase(course.getStatus())) {
            throw new ValidationException(
                    "Only published courses can be enrolled in.");
        }

        Enrollment existing =
                enrollmentDAO.findByStudentAndCourse(
                        studentId, courseId);

        if (existing != null) {

            if ("ACTIVE".equalsIgnoreCase(existing.getStatus())) {
                throw new ValidationException(
                        "You are already enrolled in this course.");
            }

            if ("COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                throw new ValidationException(
                        "You have already completed this course.");
            }

            if ("DROPPED".equalsIgnoreCase(existing.getStatus())) {

                enrollmentDAO.updateStatus(
                        existing.getEnrollmentId(),
                        "ACTIVE");

                return existing.getEnrollmentId();
            }
        }

        return enrollmentDAO.create(studentId, courseId);
    }

    public List<Enrollment> getStudentEnrollments(int studentId)
            throws DatabaseException, ValidationException {

        if (studentId <= 0) {
            throw new ValidationException("Invalid student ID.");
        }

        return enrollmentDAO.findByStudent(studentId);
    }

    public boolean isEnrolled(int studentId, int courseId)
            throws DatabaseException, ValidationException {

        validateIds(studentId, courseId);

        return enrollmentDAO.isActive(studentId, courseId);
    }

    public void drop(int studentId, int courseId)
            throws DatabaseException, ValidationException {

        validateIds(studentId, courseId);

        Enrollment enrollment =
                enrollmentDAO.findByStudentAndCourse(
                        studentId, courseId);

        if (enrollment == null) {
            throw new ValidationException(
                    "You are not enrolled in this course.");
        }

        if ("COMPLETED".equalsIgnoreCase(enrollment.getStatus())) {
            throw new ValidationException(
                    "A completed course cannot be dropped.");
        }

        enrollmentDAO.updateStatus(
                enrollment.getEnrollmentId(),
                "DROPPED");
    }

    private void validateIds(int studentId, int courseId)
            throws ValidationException {

        if (studentId <= 0) {
            throw new ValidationException(
                    "Invalid student ID.");
        }

        if (courseId <= 0) {
            throw new ValidationException(
                    "Invalid course ID.");
        }
    }
}
