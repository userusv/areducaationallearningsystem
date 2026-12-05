package com.areducation.controller;

import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Quiz;
import com.areducation.model.User;
import com.areducation.service.TeacherQuizService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/teacher/quiz/edit")
public class TeacherQuizEditServlet extends HttpServlet {

    private final TeacherQuizService quizService = new TeacherQuizService();

    @Override
    protected void doGet(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("loggedInUser");

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            int quizId = Integer.parseInt(
                request.getParameter("id")
            );

            Quiz quiz = quizService.getOwnedQuiz(
                quizId,
                user.getUserId()
            );

            request.setAttribute("quiz", quiz);

            request.getRequestDispatcher(
                "/teacher/quiz-edit.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                request.getContextPath() + "/teacher/dashboard"
            );

        } catch (ValidationException | DatabaseException e) {

            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher(
                "/teacher/dashboard.jsp"
            ).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                           HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("loggedInUser");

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

            String title = request.getParameter("title");
            String description = request.getParameter("description");

            int timeLimit = Integer.parseInt(
                request.getParameter("timeLimit")
            );

            double passingScore = Double.parseDouble(
                request.getParameter("passingScore")
            );

            quizService.updateQuiz(
                quizId,
                user.getUserId(),
                title,
                description,
                timeLimit,
                passingScore
            );

            response.sendRedirect(
                request.getContextPath()
                + "/teacher/quiz?id="
                + quizId
            );

        } catch (NumberFormatException e) {

            request.setAttribute(
                "error",
                "Please enter valid numeric values."
            );

            request.getRequestDispatcher(
                "/teacher/quiz-edit.jsp"
            ).forward(request, response);

        } catch (ValidationException | DatabaseException e) {

            request.setAttribute(
                "error",
                e.getMessage()
            );

            request.getRequestDispatcher(
                "/teacher/quiz-edit.jsp"
            ).forward(request, response);
        }
    }
}
