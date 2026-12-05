package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.Lesson;
import com.areducation.model.User;
import com.areducation.service.ARService;
import com.areducation.service.CourseService;
import com.areducation.service.LessonService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/ar/create")
public class TeacherARCreateServlet extends HttpServlet {

    private ARService arService;
    private LessonService lessonService;
    private CourseService courseService;

    @Override
    public void init() {
        arService = new ARService();
        lessonService = new LessonService();
        courseService = new CourseService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int lessonId = parseLessonId(request);

            Lesson lesson =
                    lessonService.getLesson(lessonId);

            if (lesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson not found."
                );
                return;
            }

            Course course =
                    courseService.getCourse(
                            lesson.getCourseId()
                    );

            if (course == null || !isOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to manage this lesson."
                );
                return;
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("course", course);

            request.getRequestDispatcher(
                    "/teacher/ar-create.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid lesson ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load lesson.",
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
            int lessonId = parseLessonId(request);

            Lesson lesson =
                    lessonService.getLesson(lessonId);

            if (lesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson not found."
                );
                return;
            }

            Course course =
                    courseService.getCourse(
                            lesson.getCourseId()
                    );

            if (course == null || !isOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to manage this lesson."
                );
                return;
            }

            String title = request.getParameter("title");
            String description =
                    request.getParameter("description");
            String markerCode =
                    request.getParameter("markerCode");
            String resourceType =
                    request.getParameter("resourceType");
            String resourceUrl =
                    request.getParameter("resourceUrl");
            String instructions =
                    request.getParameter("instructions");
            String status =
                    request.getParameter("status");

            int arId = arService.createResource(
                    lessonId,
                    title,
                    description,
                    markerCode,
                    resourceType,
                    resourceUrl,
                    instructions,
                    status
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/teacher/lesson/edit?id="
                            + lessonId
                            + "&arCreated="
                            + arId
            );

        } catch (ValidationException e) {

            request.setAttribute("error", e.getMessage());

            try {
                int lessonId = parseLessonId(request);

                Lesson lesson =
                        lessonService.getLesson(lessonId);

                if (lesson != null) {
                    Course course =
                            courseService.getCourse(
                                    lesson.getCourseId()
                            );

                    request.setAttribute(
                            "lesson",
                            lesson
                    );

                    request.setAttribute(
                            "course",
                            course
                    );
                }

            } catch (Exception ignored) {
            }

            request.getRequestDispatcher(
                    "/teacher/ar-create.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to create AR resource.",
                    e
            );
        }
    }

    private int parseLessonId(
            HttpServletRequest request) {

        String value =
                request.getParameter("lessonId");

        if (value == null || value.trim().isEmpty()) {
            throw new NumberFormatException();
        }

        return Integer.parseInt(value);
    }

    private boolean isOwner(
            HttpServletRequest request,
            Course course) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return false;
        }

        User user =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        return user != null
                && user.getUserId()
                == course.getTeacherId();
    }
}
