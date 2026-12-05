package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.ARResource;
import com.areducation.model.Lesson;
import com.areducation.model.Course;
import com.areducation.model.Quiz;
import com.areducation.service.ARService;
import com.areducation.service.LessonService;
import com.areducation.service.CourseService;
import com.areducation.service.QuizService;
import com.areducation.service.EnrollmentService;
import com.areducation.service.ProgressService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/student/lesson")
public class StudentLessonServlet extends HttpServlet {

    private LessonService lessonService;
    private CourseService courseService;
    private ARService arService;
    private QuizService quizService;
    private ProgressService progressService;
    private EnrollmentService enrollmentService;

    @Override
    public void init() {
        lessonService = new LessonService();
        courseService = new CourseService();
        arService = new ARService();
        quizService = new QuizService();
        progressService = new ProgressService();
        enrollmentService = new EnrollmentService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String idParameter = request.getParameter("id");

        try {

            int lessonId = Integer.parseInt(idParameter);

            Lesson lesson =
                    lessonService.getLesson(lessonId);

            if (lesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson not found."
                );
                return;
            }

            /*
             * Resolve the owning course directly from the database.
             * Student lesson access follows course status.
             */
            Course course =
                    courseService.getCourse(lesson.getCourseId());

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course for this lesson was not found."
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

            jakarta.servlet.http.HttpSession accessSession =
                    request.getSession(false);

            if (accessSession == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );
                return;
            }

            com.areducation.model.User accessUser =
                    (com.areducation.model.User)
                            accessSession.getAttribute("user");

            if (accessUser == null
                    || !"STUDENT".equalsIgnoreCase(accessUser.getRole())) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp"
                );
                return;
            }

            if (!enrollmentService.isEnrolled(
                    accessUser.getUserId(),
                    lesson.getCourseId())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not enrolled in this course."
                );
                return;
            }

            List<ARResource> arResources =
                    arService.getResourcesByLesson(lessonId);

            List<Quiz> quizzes =
                    quizService.getQuizzesByLesson(lessonId);

            jakarta.servlet.http.HttpSession session =
                    request.getSession(false);

            if (session != null) {

                com.areducation.model.User user =
                        (com.areducation.model.User)
                                session.getAttribute("user");

                if (user != null
                        && "STUDENT".equals(user.getRole())) {

                    com.areducation.model.Progress progress =
                            progressService.getProgress(
                                    user.getUserId(),
                                    lessonId
                            );

                    if (progress == null
                            || "NOT_STARTED".equals(progress.getStatus())) {

                        progressService.updateProgress(
                                user.getUserId(),
                                lessonId,
                                25
                        );
                    }
                }
            }

            request.setAttribute("lesson", lesson);
            
            request.setAttribute(
                    "courseId",
                    lesson.getCourseId()
            );
            request.setAttribute("arResources", arResources);
            request.setAttribute("quizzes", quizzes);

            request.getRequestDispatcher(
                    "/student/lesson.jsp"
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
}
