package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Course;
import com.areducation.model.ARResource;
import com.areducation.model.Lesson;
import com.areducation.model.Quiz;
import com.areducation.model.User;
import com.areducation.service.CourseService;
import com.areducation.service.LessonService;
import com.areducation.service.ARService;
import com.areducation.service.QuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/lesson/edit")
public class TeacherLessonEditServlet extends HttpServlet {

    private LessonService lessonService;
    private CourseService courseService;
    private ARService arService;
    private QuizService quizService;

    @Override
    public void init() {
        lessonService = new LessonService();
        courseService = new CourseService();
        arService = new ARService();
        quizService = new QuizService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int lessonId = parseId(request);

            Lesson lesson = lessonService.getLesson(lessonId);

            if (lesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson not found."
                );
                return;
            }

            Course course =
                    courseService.getCourse(lesson.getCourseId());

            if (course == null || !isOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to edit this lesson."
                );
                return;
            }

            request.setAttribute("lesson", lesson);
            request.setAttribute("course", course);

            java.util.List<ARResource> arResources =
                    arService.getResourcesByLesson(lessonId);

            java.util.List<Quiz> quizzes =
                    quizService.getQuizzesByLesson(lessonId);

            request.setAttribute("arResources", arResources);
            request.setAttribute("quizzes", quizzes);

            request.getRequestDispatcher(
                    "/teacher/lesson-edit.jsp"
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
            int lessonId = parseId(request);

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
                    courseService.getCourse(lesson.getCourseId());

            if (course == null || !isOwner(request, course)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not authorized to edit this lesson."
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

            lessonService.updateLesson(
                    lessonId,
                    title,
                    description,
                    content,
                    sequenceNo
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/teacher/course?id="
                            + course.getCourseId()
            );

        } catch (ValidationException e) {

            request.setAttribute("error", e.getMessage());

            try {
                int lessonId = parseId(request);
                Lesson lesson = lessonService.getLesson(lessonId);

                if (lesson != null) {
                    Course course =
                            courseService.getCourse(
                                    lesson.getCourseId()
                            );

                    request.setAttribute("lesson", lesson);
                    request.setAttribute("course", course);
                }
            } catch (Exception ignored) {
            }

            request.getRequestDispatcher(
                    "/teacher/lesson-edit.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to update lesson.",
                    e
            );
        }
    }

    private int parseId(HttpServletRequest request) {

        String value = request.getParameter("id");

        if (value == null || value.trim().isEmpty()) {
            throw new NumberFormatException();
        }

        return Integer.parseInt(value);
    }

    private boolean isOwner(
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
