package com.areducation.service;

import com.areducation.dao.CourseDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;

import java.util.List;

public class CourseService {

    private final CourseDAO courseDAO;

    public CourseService() {
        this.courseDAO = new CourseDAO();
    }

    public Course getCourse(int courseId)
            throws DatabaseException, ValidationException {

        if (courseId <= 0) {
            throw new ValidationException("Invalid course ID.");
        }

        return courseDAO.findById(courseId);
    }

    public List<Course> getCoursesByTeacher(int teacherId)
            throws DatabaseException, ValidationException {

        if (teacherId <= 0) {
            throw new ValidationException("Invalid teacher ID.");
        }

        return courseDAO.findByTeacher(teacherId);
    }

    public List<Course> getPublishedCourses()
            throws DatabaseException {

        return courseDAO.findPublished();
    }

    public List<Course> getAllCourses()
            throws DatabaseException {

        return courseDAO.findAll();
    }

    public int createCourse(
            String title,
            String description,
            String subject,
            int teacherId,
            String status)
            throws DatabaseException, ValidationException {

        title = title == null ? "" : title.trim();
        description = description == null ? "" : description.trim();
        subject = subject == null ? "" : subject.trim();
        status = status == null ? "DRAFT" : status.trim().toUpperCase();

        if (teacherId <= 0) {
            throw new ValidationException(
                    "Invalid teacher ID."
            );
        }

        if (title.isEmpty()) {
            throw new ValidationException(
                    "Course title is required."
            );
        }

        if (title.length() > 150) {
            throw new ValidationException(
                    "Course title must be 150 characters or less."
            );
        }

        if (subject.isEmpty()) {
            throw new ValidationException(
                    "Course subject is required."
            );
        }

        if (subject.length() > 100) {
            throw new ValidationException(
                    "Course subject must be 100 characters or less."
            );
        }

        if (description.length() > 65535) {
            throw new ValidationException(
                    "Course description is too long."
            );
        }

        if (!status.equals("DRAFT")
                && !status.equals("PUBLISHED")
                && !status.equals("ARCHIVED")) {

            throw new ValidationException(
                    "Invalid course status."
            );
        }

        Course course = new Course();

        course.setTitle(title);
        course.setDescription(
                description.isEmpty() ? null : description
        );
        course.setSubject(subject);
        course.setTeacherId(teacherId);
        course.setStatus(status);

        return courseDAO.create(course);
    }

    public boolean updateCourse(
            int courseId,
            String title,
            String description,
            String subject,
            String status,
            int teacherId)
            throws DatabaseException, ValidationException {

        title = title == null ? "" : title.trim();
        description = description == null ? "" : description.trim();
        subject = subject == null ? "" : subject.trim();
        status = status == null ? "DRAFT" : status.trim().toUpperCase();

        if (courseId <= 0) {
            throw new ValidationException(
                    "Invalid course ID."
            );
        }

        if (teacherId <= 0) {
            throw new ValidationException(
                    "Invalid teacher ID."
            );
        }

        if (title.isEmpty()) {
            throw new ValidationException(
                    "Course title is required."
            );
        }

        if (title.length() > 150) {
            throw new ValidationException(
                    "Course title must be 150 characters or less."
            );
        }

        if (subject.isEmpty()) {
            throw new ValidationException(
                    "Course subject is required."
            );
        }

        if (subject.length() > 100) {
            throw new ValidationException(
                    "Course subject must be 100 characters or less."
            );
        }

        if (description.length() > 65535) {
            throw new ValidationException(
                    "Course description is too long."
            );
        }

        if (!status.equals("DRAFT")
                && !status.equals("PUBLISHED")
                && !status.equals("ARCHIVED")) {

            throw new ValidationException(
                    "Invalid course status."
            );
        }

        Course course = courseDAO.findById(courseId);

        if (course == null) {
            throw new ValidationException(
                    "Course not found."
            );
        }

        if (course.getTeacherId() != teacherId) {
            throw new ValidationException(
                    "You are not authorized to update this course."
            );
        }

        course.setTitle(title);
        course.setDescription(
                description.isEmpty() ? null : description
        );
        course.setSubject(subject);
        course.setStatus(status);

        boolean updated = courseDAO.update(course);

        if (!updated) {
            throw new DatabaseException(
                    "Course could not be updated."
            );
        }

        return true;
    }


    public boolean archiveCourse(
            int courseId,
            int teacherId)
            throws DatabaseException, ValidationException {

        if (courseId <= 0) {
            throw new ValidationException(
                    "Invalid course ID."
            );
        }

        if (teacherId <= 0) {
            throw new ValidationException(
                    "Invalid teacher ID."
            );
        }

        Course course = courseDAO.findById(courseId);

        if (course == null) {
            throw new ValidationException(
                    "Course not found."
            );
        }

        if (course.getTeacherId() != teacherId) {
            throw new ValidationException(
                    "You are not authorized to archive this course."
            );
        }

        if ("ARCHIVED".equals(course.getStatus())) {
            throw new ValidationException(
                    "Course is already archived."
            );
        }

        boolean archived =
                courseDAO.archive(courseId, teacherId);

        if (!archived) {
            throw new DatabaseException(
                    "Course could not be archived."
            );
        }

        return true;
    }

}
