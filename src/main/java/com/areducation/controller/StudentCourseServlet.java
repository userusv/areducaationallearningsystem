package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.ARResource;
import com.areducation.model.Course;
import com.areducation.model.Lesson;
import com.areducation.model.Progress;
import com.areducation.model.Quiz;
import com.areducation.model.User;
import com.areducation.service.ARService;
import com.areducation.service.CourseService;
import com.areducation.service.EnrollmentService;
import com.areducation.service.LessonService;
import com.areducation.service.ProgressService;
import com.areducation.service.QuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/course")
public class StudentCourseServlet extends HttpServlet {

    private CourseService courseService;
    private LessonService lessonService;
    private ARService arService;
    private QuizService quizService;
    private ProgressService progressService;
    private EnrollmentService enrollmentService;

    @Override
    public void init() {
        courseService = new CourseService();
        lessonService = new LessonService();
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

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null || !"STUDENT".equals(user.getRole())) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        String idParameter = request.getParameter("id");

        try {

            if (idParameter == null || idParameter.trim().isEmpty()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Course ID is required."
                );
                return;
            }

            int courseId = Integer.parseInt(idParameter);

            Course course = courseService.getCourse(courseId);

            if (course == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Course not found."
                );
                return;
            }

            /*
             * Database course status is authoritative.
             * Students can only open PUBLISHED courses.
             */
            if (!"PUBLISHED".equalsIgnoreCase(course.getStatus())) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "This course is not currently available to students."
                );
                return;
            }

            /*
             * Students should only access courses in which
             * they are enrolled.
             */
            if (!enrollmentService.isEnrolled(
                    user.getUserId(),
                    courseId)) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You are not enrolled in this course."
                );
                return;
            }

            List<Lesson> lessons =
                    lessonService.getLessonsByCourse(courseId);

            Map<Integer, Progress> progressByLesson =
                    new HashMap<>();

            Map<Integer, List<ARResource>> arByLesson =
                    new HashMap<>();

            Map<Integer, List<Quiz>> quizzesByLesson =
                    new HashMap<>();

            double totalProgress = 0;

            for (Lesson lesson : lessons) {

                Progress progress =
                        progressService.getProgress(
                                user.getUserId(),
                                lesson.getLessonId()
                        );

                progressByLesson.put(
                        lesson.getLessonId(),
                        progress
                );

                if (progress != null) {
                    totalProgress +=
                            progress.getCompletionPercentage();
                }

                List<ARResource> resources =
                        arService.getResourcesByLesson(
                                lesson.getLessonId()
                        );

                arByLesson.put(
                        lesson.getLessonId(),
                        resources != null
                                ? resources
                                : new ArrayList<>()
                );

                List<Quiz> quizzes =
                        quizService.getQuizzesByLesson(
                                lesson.getLessonId()
                        );

                quizzesByLesson.put(
                        lesson.getLessonId(),
                        quizzes != null
                                ? quizzes
                                : new ArrayList<>()
                );
            }

            int courseProgress = 0;

            if (!lessons.isEmpty()) {
                courseProgress =
                        (int) Math.round(
                                totalProgress / lessons.size()
                        );
            }

            request.setAttribute("course", course);
            request.setAttribute("lessons", lessons);
            request.setAttribute(
                    "progressByLesson",
                    progressByLesson
            );
            request.setAttribute(
                    "arByLesson",
                    arByLesson
            );
            request.setAttribute(
                    "quizzesByLesson",
                    quizzesByLesson
            );
            request.setAttribute(
                    "courseProgress",
                    courseProgress
            );

            request.getRequestDispatcher(
                    "/student/course.jsp"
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
}
