package com.areducation.controller;

import com.areducation.dao.UserDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.User;
import com.areducation.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/student/profile")
public class StudentProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final UserService userService = new UserService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        User sessionUser =
                (User) session.getAttribute("loggedInUser");

        if (sessionUser == null
                || !"STUDENT".equals(sessionUser.getRole())) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        try {
            User user = userDAO.findById(
                    sessionUser.getUserId()
            );

            if (user == null) {
                session.invalidate();

                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
                return;
            }

            session.setAttribute("user", user);
            session.setAttribute("loggedInUser", user);
            request.setAttribute("user", user);

            request.getRequestDispatcher(
                    "/student/profile.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            request.setAttribute(
                    "error",
                    "Unable to load your profile. Please try again."
            );

            request.getRequestDispatcher(
                    "/error.jsp"
            ).forward(request, response);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        User sessionUser =
                (User) session.getAttribute("loggedInUser");

        if (sessionUser == null
                || !"STUDENT".equals(sessionUser.getRole())) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {

            userService.updateProfile(
                    sessionUser.getUserId(),
                    name,
                    email,
                    password
            );

            User updatedUser = userDAO.findById(
                    sessionUser.getUserId()
            );

            session.setAttribute("user", updatedUser);
            session.setAttribute("loggedInUser", updatedUser);

            response.sendRedirect(
                    request.getContextPath()
                            + "/student/profile?success=1"
            );

        } catch (ValidationException e) {

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            try {
                User user = userDAO.findById(
                        sessionUser.getUserId()
                );

                request.setAttribute(
                        "user",
                        user
                );

            } catch (DatabaseException databaseException) {

                request.setAttribute(
                        "error",
                        "Unable to load your profile."
                );
            }

            request.getRequestDispatcher(
                    "/student/profile.jsp"
            ).forward(request, response);

        } catch (DatabaseException e) {

            request.setAttribute(
                    "error",
                    "Unable to update your profile. Please try again."
            );

            request.getRequestDispatcher(
                    "/error.jsp"
            ).forward(request, response);
        }
    }
}
