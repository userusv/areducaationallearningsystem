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

@WebServlet("/teacher/quiz/create")
public class TeacherQuizCreateServlet extends HttpServlet {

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

        String lessonIdParam = request.getParameter("lessonId");

        if (lessonIdParam != null && !lessonIdParam.trim().isEmpty()) {
            try {
                int lessonId = Integer.parseInt(lessonIdParam);
                request.setAttribute("lessonId", lessonId);
            } catch (NumberFormatException ignored) {
                // JSP will simply show an empty field.
            }
        }

        request.getRequestDispatcher(
                "/teacher/quiz-create.jsp"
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

            int lessonId =
                    Integer.parseInt(
                            request.getParameter("lessonId")
                    );

            String title =
                    request.getParameter("title");

            String description =
                    request.getParameter("description");

            int timeLimit =
                    Integer.parseInt(
                            request.getParameter("timeLimit")
                    );

            double passingScore =
                    Double.parseDouble(
                            request.getParameter("passingScore")
                    );

            int quizId =
                    quizService.createQuiz(
                            lessonId,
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

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid quiz values."
            );

        } catch (ValidationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.getRequestDispatcher(
                    "/teacher/quiz-create.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            throw new ServletException(
                    "Unable to create quiz.",
                    e
            );
        }
    }
}
