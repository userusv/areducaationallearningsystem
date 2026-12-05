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

@WebServlet("/teacher/question/delete")
public class TeacherQuestionDeleteServlet extends HttpServlet {

    private TeacherQuizService quizService;

    @Override
    public void init() {
        quizService = new TeacherQuizService();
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

            int questionId =
                    Integer.parseInt(
                            request.getParameter("questionId")
                    );

            int quizId =
                    Integer.parseInt(
                            request.getParameter("quizId")
                    );

            quizService.deleteQuestion(
                    questionId,
                    user.getUserId()
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/quiz?id="
                    + quizId
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid question ID."
            );

        } catch (ValidationException e) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    e.getMessage()
            );

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to delete question.",
                    e
            );
        }
    }
}
