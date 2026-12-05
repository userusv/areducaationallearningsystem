package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.Enrollment;
import com.areducation.model.Lesson;
import com.areducation.model.Progress;
import com.areducation.model.User;
import com.areducation.service.CourseService;
import com.areducation.service.EnrollmentService;
import com.areducation.service.LessonService;
import com.areducation.service.ProgressService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/student/dashboard")
public class StudentDashboardServlet extends HttpServlet {

    private CourseService courseService;
    private EnrollmentService enrollmentService;
    private LessonService lessonService;
    private ProgressService progressService;

    @Override
    public void init() {
        courseService = new CourseService();
        enrollmentService = new EnrollmentService();
        lessonService = new LessonService();
        progressService = new ProgressService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        User user =
                (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {

            int studentId = user.getUserId();

            /*
             * Load all student enrollments.
             */
            List<Enrollment> enrollments =
                    enrollmentService.getStudentEnrollments(
                            studentId);

            /*
             * Load all published courses for the
             * "Available Courses" section.
             */
            List<Course> publishedCourses =
                    courseService.getPublishedCourses();

            /*
             * Store course IDs that the student already
             * owns through an enrollment.
             */
            Set<Integer> enrolledCourseIds =
                    new HashSet<>();

            /*
             * Courses actually displayed in
             * "My Learning".
             */
            List<Course> enrolledCourses =
                    new ArrayList<>();

            /*
             * Course -> lessons.
             */
            Map<Integer, List<Lesson>> lessonsByCourse =
                    new HashMap<>();

            /*
             * Lesson ID -> progress.
             */
            Map<Integer, Progress> progressByLesson =
                    new HashMap<>();

            /*
             * Course ID -> enrollment status.
             */
            Map<Integer, String> enrollmentStatusByCourse =
                    new HashMap<>();

            /*
             * Get all progress records once.
             */
            List<Progress> studentProgress =
                    progressService.getStudentProgress(
                            studentId);

            for (Progress progress : studentProgress) {

                progressByLesson.put(
                        progress.getLessonId(),
                        progress);
            }

            /*
             * Build the student's enrolled-course list.
             *
             * DROPPED enrollments are not shown as active
             * learning courses.
             */
            for (Enrollment enrollment : enrollments) {

                String status =
                        enrollment.getStatus();

                if ("DROPPED".equalsIgnoreCase(status)) {
                    continue;
                }

                int courseId =
                        enrollment.getCourseId();

                enrolledCourseIds.add(courseId);

                enrollmentStatusByCourse.put(
                        courseId,
                        status);

                Course course =
                        courseService.getCourse(courseId);

                /*
                 * Course status is authoritative for the student side.
                 * An ACTIVE enrollment does NOT make an ARCHIVED or DRAFT
                 * course available to the student.
                 */
                if (course != null
                        && "PUBLISHED".equalsIgnoreCase(course.getStatus())) {

                    enrolledCourses.add(course);

                    List<Lesson> lessons =
                            lessonService.getLessonsByCourse(
                                    courseId);

                    lessonsByCourse.put(
                            courseId,
                            lessons);
                }
            }

            /*
             * Available courses are published courses
             * that are not already enrolled.
             */
            List<Course> availableCourses =
                    new ArrayList<>();

            for (Course course : publishedCourses) {

                if (!enrolledCourseIds.contains(
                        course.getCourseId())) {

                    availableCourses.add(course);
                }
            }

            request.setAttribute(
                    "user",
                    user);

            request.setAttribute(
                    "enrolledCourses",
                    enrolledCourses);

            request.setAttribute(
                    "availableCourses",
                    availableCourses);

            request.setAttribute(
                    "lessonsByCourse",
                    lessonsByCourse);

            request.setAttribute(
                    "progressByLesson",
                    progressByLesson);

            request.setAttribute(
                    "enrollmentStatusByCourse",
                    enrollmentStatusByCourse);

            request.getRequestDispatcher(
                    "/student/dashboard.jsp")
                    .forward(request, response);

        } catch (ValidationException e) {

            throw new ServletException(
                    "Unable to validate student dashboard data.",
                    e);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load student dashboard.",
                    e);
        }
    }
}
