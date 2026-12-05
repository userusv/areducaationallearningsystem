package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.Enrollment;
import com.areducation.model.Student;
import com.areducation.service.CourseService;
import com.areducation.service.EnrollmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/student/enrollments")
public class StudentEnrollmentServlet extends HttpServlet {

    private EnrollmentService enrollmentService;
    private CourseService courseService;

    @Override
    public void init() {
        enrollmentService = new EnrollmentService();
        courseService = new CourseService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Student student =
                getStudent(request.getSession(false));

        if (student == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            List<Enrollment> enrollments =
                    enrollmentService.getStudentEnrollments(
                            student.getUserId());

            List<Course> courses =
                    courseService.getPublishedCourses();

            Set<Integer> enrolledCourseIds =
                    new HashSet<>();

            for (Enrollment enrollment : enrollments) {
                if ("ACTIVE".equalsIgnoreCase(
                        enrollment.getStatus())) {

                    enrolledCourseIds.add(
                            enrollment.getCourseId());
                }
            }

            request.setAttribute(
                    "enrollments", enrollments);

            request.setAttribute(
                    "courses", courses);

            request.setAttribute(
                    "enrolledCourseIds",
                    enrolledCourseIds);

            request.getRequestDispatcher(
                    "/student/enrollments.jsp")
                    .forward(request, response);

        } catch (DatabaseException | ValidationException e) {

            throw new ServletException(
                    "Unable to load enrollments.", e);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Student student =
                getStudent(request.getSession(false));

        if (student == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {

            int courseId =
                    Integer.parseInt(
                            request.getParameter("courseId"));

            enrollmentService.enroll(
                    student.getUserId(),
                    courseId);

            response.sendRedirect(
                    request.getContextPath()
                            + "/student/enrollments?success=enrolled");

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/student/enrollments?error="
                            + encode("Invalid course ID."));

        } catch (DatabaseException | ValidationException e) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/student/enrollments?error="
                            + encode(e.getMessage()));
        }
    }

    private Student getStudent(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object user =
                session.getAttribute("loggedInUser");

        if (user instanceof Student) {
            return (Student) user;
        }

        return null;
    }

    private String encode(String value) {
        return URLEncoder.encode(
                value == null ? "Unknown error." : value,
                StandardCharsets.UTF_8);
    }
}
