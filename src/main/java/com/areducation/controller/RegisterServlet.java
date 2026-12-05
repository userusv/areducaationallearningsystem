package com.areducation.controller;

import com.areducation.exception.ValidationException;
import com.areducation.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/register.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("name", name);
        request.setAttribute("email", email);

        try {

            if (name == null || name.isBlank()) {
                throw new ValidationException("Name is required.");
            }

            if (email == null || email.isBlank()) {
                throw new ValidationException("Email is required.");
            }

            if (password == null || password.isBlank()) {
                throw new ValidationException("Password is required.");
            }

            if (confirmPassword == null ||
                    !password.equals(confirmPassword)) {

                throw new ValidationException(
                        "Passwords do not match."
                );
            }

            if (password.length() < 6) {
                throw new ValidationException(
                        "Password must contain at least 6 characters."
                );
            }

            /*
             * Public registration creates STUDENT accounts only.
             *
             * Teacher and ADMIN accounts must not be created by
             * anonymously submitting the registration form.
             */
            int userId = userService.register(
                    name.trim(),
                    email.trim().toLowerCase(),
                    password,
                    "STUDENT"
            );

            request.getSession().setAttribute(
                    "registrationSuccess",
                    "Registration successful. You can now log in."
            );

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

        } catch (ValidationException ex) {

            request.setAttribute(
                    "error",
                    ex.getMessage()
            );

            request.getRequestDispatcher(
                    "/register.jsp"
            ).forward(request, response);

        } catch (Exception ex) {

            request.setAttribute(
                    "error",
                    "Registration failed. The email may already be registered."
            );

            request.getRequestDispatcher(
                    "/register.jsp"
            ).forward(request, response);
        }
    }
}
