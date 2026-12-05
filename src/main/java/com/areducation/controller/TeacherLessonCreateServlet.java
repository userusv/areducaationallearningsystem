package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.User;
import com.areducation.service.CourseService;
import com.areducation.service.LessonService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/lesson/create")
public class TeacherLessonCreateServlet extends HttpServlet {

    private CourseService courseService;
    private LessonService lessonService;

    @Override
    public void init() {
        courseService = new CourseService();
        lessonService = new LessonService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int courseId = parseCourseId(request);

            Course course = courseService.getCourse(courseId);

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course not found."
                );
                return;
            }

            if (!isCourseOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to manage this course."
                );
                return;
            }

            request.setAttribute("course", course);

            request.getRequestDispatcher(
                    "/teacher/lesson-create.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid course ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load course.",
                    e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int courseId = parseCourseId(request);

            Course course = courseService.getCourse(courseId);

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course not found."
                );
                return;
            }

            if (!isCourseOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to manage this course."
                );
                return;
            }

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String content = request.getParameter("content");

            int sequenceNo;

            try {
                sequenceNo = Integer.parseInt(
                        request.getParameter("sequenceNo")
                );
            } catch (NumberFormatException e) {
                throw new ValidationException(
                        "Sequence number must be a valid number."
                );
            }

            int lessonId = lessonService.createLesson(
                    courseId,
                    title,
                    description,
                    content,
                    sequenceNo
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/teacher/course?id="
                            + courseId
                            + "&created="
                            + lessonId
            );

        } catch (ValidationException e) {

            request.setAttribute("error", e.getMessage());

            try {
                int courseId = parseCourseId(request);
                Course course = courseService.getCourse(courseId);
                request.setAttribute("course", course);
            } catch (Exception ignored) {
                // Original validation error is more useful to the user.
            }

            request.getRequestDispatcher(
                    "/teacher/lesson-create.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to create lesson.",
                    e
            );
        }
    }

    private int parseCourseId(HttpServletRequest request) {

        String value = request.getParameter("courseId");

        if (value == null || value.trim().isEmpty()) {
            throw new NumberFormatException();
        }

        return Integer.parseInt(value);
    }

    private boolean isCourseOwner(
            HttpServletRequest request,
            Course course) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return false;
        }

        User user =
                (User) session.getAttribute("loggedInUser");

        return user != null
                && user.getUserId() == course.getTeacherId();
    }
}
