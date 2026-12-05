package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Option;
import com.areducation.model.Question;
import com.areducation.model.Quiz;
import com.areducation.model.User;
import com.areducation.service.EnrollmentService;
import com.areducation.service.LessonService;
import com.areducation.service.ProgressService;
import com.areducation.service.QuizAttemptService;
import com.areducation.service.QuizService;
import com.areducation.model.Lesson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/student/quiz")
public class StudentQuizServlet extends HttpServlet {

    private QuizService quizService;
    private QuizAttemptService quizAttemptService;
    private ProgressService progressService;
    private EnrollmentService enrollmentService;
    private LessonService lessonService;

    @Override
    public void init() {
        quizService = new QuizService();
        quizAttemptService = new QuizAttemptService();
        progressService = new ProgressService();
        enrollmentService = new EnrollmentService();
        lessonService = new LessonService();
    }

    private User getLoggedInStudent(HttpServletRequest request)
            throws ServletException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        User user =
                (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return null;
        }

        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            return null;
        }

        return user;
    }

    private boolean isStudentEnrolled(
            int quizId,
            int studentId)
            throws DatabaseException, ValidationException {

        Quiz quiz = quizService.getQuiz(quizId);


        if (quiz == null) {
            return false;
        }

        Lesson lesson =
                lessonService.getLesson(quiz.getLessonId());

        if (lesson == null) {
            return false;
        }

        return enrollmentService.isEnrolled(
                studentId,
                lesson.getCourseId()
        );
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInStudent(request);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String idParameter =
                request.getParameter("id");

        try {

            int quizId =
                    Integer.parseInt(idParameter);

            Quiz quiz =
                    quizService.getQuiz(quizId);

            if (quiz == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Quiz not found."
                );
                return;
            }

            if (!isStudentEnrolled(
                    quizId,
                    user.getUserId())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You must be enrolled in this course to take this quiz."
                );
                return;
            }

            List<Question> questions =
                    quizService.getQuestions(quizId);

            Map<Integer, List<Option>>
                    optionsByQuestion =
                    quizService.getQuizOptions(quizId);

            request.setAttribute(
                    "quiz",
                    quiz
            );

            request.setAttribute(
                    "questions",
                    questions
            );

            request.setAttribute(
                    "optionsByQuestion",
                    optionsByQuestion
            );

            request.getRequestDispatcher(
                    "/student/quiz.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid quiz ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load quiz.",
                    e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = getLoggedInStudent(request);

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String idParameter =
                request.getParameter("quizId");

        try {

            int quizId =
                    Integer.parseInt(idParameter);

            Quiz quiz =
                    quizService.getQuiz(quizId);

            if (quiz == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Quiz not found."
                );
                return;
            }

            // Preserve the quiz's real lesson and course for the result page.
            int lessonId = quiz.getLessonId();

            Lesson resultLesson =
                    lessonService.getLesson(lessonId);

            if (resultLesson == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Lesson for this quiz was not found."
                );
                return;
            }

            int courseId = resultLesson.getCourseId();

            request.setAttribute("lessonId", lessonId);
            request.setAttribute("courseId", courseId);

            if (!isStudentEnrolled(
                    quizId,
                    user.getUserId())) {

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You must be enrolled in this course to submit this quiz."
                );
                return;
            }

            List<Question> questions =
                    quizService.getQuestions(quizId);

            Map<Integer, List<Option>>
                    optionsByQuestion =
                    quizService.getQuizOptions(quizId);

            Map<Integer, Integer>
                    studentAnswers =
                    new HashMap<>();

            for (Question question : questions) {

                String answer =
                        request.getParameter(
                                "question_"
                                + question.getQuestionId()
                        );

                if (answer != null
                        && !answer.isBlank()) {

                    try {

                        int optionId =
                                Integer.parseInt(answer);

                        studentAnswers.put(
                                question.getQuestionId(),
                                optionId
                        );

                    } catch (NumberFormatException ignored) {
                        // Invalid answer = unanswered
                    }
                }
            }

            int score =
                    quizService.calculateScore(
                            questions,
                            studentAnswers,
                            optionsByQuestion
                    );

            double percentage =
                    quizService.calculatePercentage(
                            score,
                            questions
                    );

            boolean passed =
                    quizService.isPassed(
                            percentage,
                            quiz
                    );

            int attemptId =
                    quizAttemptService.saveAttempt(
                            quizId,
                            user.getUserId(),
                            score,
                            percentage
                    );

            if (passed) {

                progressService.updateProgress(
                        user.getUserId(),
                        quiz.getLessonId(),
                        100
                );

            } else {

                progressService.updateProgress(
                        user.getUserId(),
                        quiz.getLessonId(),
                        Math.max(25, percentage)
                );
            }

            request.setAttribute(
                    "quiz",
                    quiz
            );

            request.setAttribute(
                    "score",
                    score
            );

            request.setAttribute(
                    "percentage",
                    percentage
            );

            request.setAttribute(
                    "passed",
                    passed
            );

            request.setAttribute(
                    "attemptId",
                    attemptId
            );

            request.getRequestDispatcher(
                    "/student/quiz-result.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid quiz ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to submit quiz.",
                    e
            );
        }
    }
}
