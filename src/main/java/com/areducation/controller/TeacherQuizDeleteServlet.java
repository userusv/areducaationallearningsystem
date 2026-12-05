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

import java.io.IOException;

@WebServlet("/teacher/quiz/delete")
public class TeacherQuizDeleteServlet extends HttpServlet {

    private final TeacherQuizService quizService =
            new TeacherQuizService();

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
            int quizId = Integer.parseInt(
                    request.getParameter("quizId")
            );

            quizService.deleteQuiz(
                    quizId,
                    user.getUserId()
            );

            response.sendRedirect(
                    request.getContextPath()
                    + "/teacher/dashboard"
            );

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
}
