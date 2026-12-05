package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Option;
import com.areducation.model.Question;
import com.areducation.model.Quiz;
import com.areducation.model.User;
import com.areducation.service.TeacherQuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@WebServlet("/teacher/quiz")
public class TeacherQuizServlet extends HttpServlet {

    private TeacherQuizService quizService;

    @Override
    public void init() {
        quizService = new TeacherQuizService();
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
                    request.getContextPath()
                    + "/login.jsp"
            );
            return;
        }

        User user =
                (User) session.getAttribute(
                        "loggedInUser"
                );

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp"
            );
            return;
        }

        try {

            int quizId =
                    Integer.parseInt(
                            request.getParameter("id")
                    );

            Quiz quiz =
                    quizService.getOwnedQuiz(
                            quizId,
                            user.getUserId()
                    );

            List<Question> questions =
                    quizService.getQuestions(
                            quizId,
                            user.getUserId()
                    );

            Map<Integer, List<Option>> options =
                    new HashMap<>();

            for (Question question : questions) {

                options.put(
                        question.getQuestionId(),
                        quizService.getOptions(
                                question.getQuestionId(),
                                user.getUserId()
                        )
                );
            }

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
                    options
            );

            request.getRequestDispatcher(
                    "/teacher/quiz.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid quiz ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to load teacher quiz.",
                    e
            );
        }
    }
}
