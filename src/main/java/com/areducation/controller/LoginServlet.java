package com.areducation.controller;

import com.areducation.exception.AuthenticationException;
import com.areducation.exception.DatabaseException;
import com.areducation.model.User;
import com.areducation.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");

            redirectByRole(request, response, user);
            return;
        }

        request.getRequestDispatcher("/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        request.setAttribute("email", email);

        try {
            User user = userService.authenticate(email, password);

            HttpSession session = request.getSession(true);

            session.setAttribute("user", user);
            session.setAttribute("loggedInUser", user);
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getName());
            session.setAttribute("role", user.getRole());

            redirectByRole(request, response, user);

        } catch (AuthenticationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.getRequestDispatcher("/login.jsp")
                    .forward(request, response);

        } catch (DatabaseException e) {

            request.setAttribute(
                    "error",
                    "Unable to connect to the database. Please try again."
            );

            request.getRequestDispatcher("/login.jsp")
                    .forward(request, response);
        }
    }

    private void redirectByRole(
            HttpServletRequest request,
            HttpServletResponse response,
            User user)
            throws IOException {

        String context = request.getContextPath();

        switch (user.getRole()) {
            case "STUDENT":
                response.sendRedirect(
                        context + "/student/dashboard"
                );
                break;

            case "TEACHER":
                response.sendRedirect(
                        context + "/teacher/dashboard"
                );
                break;

            case "ADMIN":
                response.sendRedirect(
                        context + "/admin/dashboard"
                );
                break;

            default:
                response.sendRedirect(
                        context + "/login"
                );
                break;
        }
    }
}
