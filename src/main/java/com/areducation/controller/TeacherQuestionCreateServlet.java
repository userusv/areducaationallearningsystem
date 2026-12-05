package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.User;
import com.areducation.service.TeacherQuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/teacher/question/create")
public class TeacherQuestionCreateServlet extends HttpServlet {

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

        request.getRequestDispatcher(
                "/teacher/question-create.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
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
                            request.getParameter("quizId")
                    );

            String questionText =
                    request.getParameter("questionText");

            int marks =
                    Integer.parseInt(
                            request.getParameter("marks")
                    );

            String[] optionTexts = {
                    request.getParameter("option1"),
                    request.getParameter("option2"),
                    request.getParameter("option3"),
                    request.getParameter("option4")
            };

            int correctIndex =
                    Integer.parseInt(
                            request.getParameter("correctIndex")
                    );

            quizService.createQuestion(
                    quizId,
                    user.getUserId(),
                    questionText,
                    marks,
                    optionTexts,
                    correctIndex
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/quiz?id="
                    + quizId
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid question values."
            );

        } catch (ValidationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.getRequestDispatcher(
                    "/teacher/question-create.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to create question.",
                    e
            );
        }
    }
}
