package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Option;
import com.areducation.model.Question;
import com.areducation.model.User;
import com.areducation.service.TeacherQuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/teacher/question/edit")
public class TeacherQuestionEditServlet extends HttpServlet {

    private final TeacherQuizService quizService =
            new TeacherQuizService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession()
                .getAttribute("loggedInUser");

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int questionId = Integer.parseInt(
                    request.getParameter("questionId")
            );

            int quizId = Integer.parseInt(
                    request.getParameter("quizId")
            );

            quizService.getOwnedQuiz(
                    quizId,
                    user.getUserId()
            );

            List<com.areducation.model.Question> questions =
                    quizService.getQuestions(
                            quizId,
                            user.getUserId()
                    );

            Question question = null;

            for (Question q : questions) {
                if (q.getQuestionId() == questionId) {
                    question = q;
                    break;
                }
            }

            if (question == null) {
                throw new ValidationException(
                        "Question not found or access denied."
                );
            }

            List<Option> options =
                    quizService.getOptions(questionId, user.getUserId());

            request.setAttribute("question", question);
            request.setAttribute("options", options);
            request.setAttribute("quizId", quizId);

            request.getRequestDispatcher(
                    "/teacher/question-edit.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/dashboard"
            );

        } catch (ValidationException | DatabaseException e) {

            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher(
                    "/teacher/dashboard.jsp"
            ).forward(request, response);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession()
                .getAttribute("loggedInUser");

        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int questionId = Integer.parseInt(
                    request.getParameter("questionId")
            );

            int quizId = Integer.parseInt(
                    request.getParameter("quizId")
            );

            String questionText =
                    request.getParameter("questionText");

            int marks = Integer.parseInt(
                    request.getParameter("marks")
            );

            int correctIndex = Integer.parseInt(
                    request.getParameter("correctIndex")
            );

            quizService.updateQuestion(
                    questionId,
                    quizId,
                    user.getUserId(),
                    questionText,
                    marks,
                    request.getParameter("option1"),
                    request.getParameter("option2"),
                    request.getParameter("option3"),
                    request.getParameter("option4"),
                    correctIndex
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/quiz?id=" + quizId
            );

        } catch (NumberFormatException e) {

            request.setAttribute(
                    "error",
                    "Please enter valid numeric values."
            );

            request.getRequestDispatcher(
                    "/teacher/question-edit.jsp"
            ).forward(request, response);

        } catch (ValidationException | DatabaseException e) {

            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher(
                    "/teacher/question-edit.jsp"
            ).forward(request, response);
        }
    }
}
