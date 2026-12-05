package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.ARResource;
import com.areducation.model.Lesson;
import com.areducation.model.Course;
import com.areducation.model.User;
import com.areducation.service.ARService;
import com.areducation.service.LessonService;
import com.areducation.service.CourseService;
import com.areducation.service.EnrollmentService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/student/ar")
public class StudentARServlet extends HttpServlet {

    private ARService arService;
    private LessonService lessonService;
    private CourseService courseService;
    private EnrollmentService enrollmentService;

    @Override
    public void init() {
        arService = new ARService();
        lessonService = new LessonService();
        courseService = new CourseService();
        enrollmentService = new EnrollmentService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String idParameter = request.getParameter("id");

        try {

            if (idParameter == null
                    || idParameter.trim().isEmpty()) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "AR resource ID is required."
                );
                return;
            }

            int arId = Integer.parseInt(idParameter);

            ARResource resource =
                    arService.getARResource(arId);

            if (resource == null) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "AR resource not found."
                );
                return;
            }

            if (!"PUBLISHED".equalsIgnoreCase(
                    resource.getStatus())) {

                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "This AR resource is not available."
                );
                return;
            }

            /*
             * ARResource already knows its lesson.
             * Therefore the viewer does NOT depend on
             * lessonId/courseId being supplied in the URL.
             */
            int lessonId = resource.getLessonId();

            Lesson lesson =
                    lessonService.getLesson(lessonId);

            if (lesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson for this AR resource was not found."
                );
                return;
            }

            Course course =
                    courseService.getCourse(lesson.getCourseId());

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course for this AR resource was not found."
                );
                return;
            }

            if (!"PUBLISHED".equalsIgnoreCase(course.getStatus())) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "This course is not currently available to students."
                );
                return;
            }

            jakarta.servlet.http.HttpSession session =
                    request.getSession(false);

            User user = session == null
                    ? null
                    : (User) session.getAttribute("loggedInUser");

            if (user == null
                    || !"STUDENT".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );
                return;
            }

            if (!enrollmentService.isEnrolled(
                    user.getUserId(),
                    lesson.getCourseId())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not enrolled in this course."
                );
                return;
            }

            if (lesson != null) {

                request.setAttribute(
                        "lessonId",
                        lesson.getLessonId()
                );

                request.setAttribute(
                        "courseId",
                        lesson.getCourseId()
                );
            } else {

                /*
                 * Fallback to URL context if the lesson
                 * cannot be loaded.
                 */
                String requestedLessonId =
                        request.getParameter("lessonId");

                String requestedCourseId =
                        request.getParameter("courseId");

                request.setAttribute(
                        "lessonId",
                        requestedLessonId
                );

                request.setAttribute(
                        "courseId",
                        requestedCourseId
                );
            }

            request.setAttribute(
                    "arResource",
                    resource
            );

            request.getRequestDispatcher(
                    "/student/ar-viewer.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid AR resource ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load AR resource.",
                    e
            );
        }
    }
}
