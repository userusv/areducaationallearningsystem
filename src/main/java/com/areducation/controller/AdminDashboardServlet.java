package com.areducation.controller;

import com.areducation.dao.UserDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("user") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        try {
            List<User> users = userDAO.findAll();
            String search = request.getParameter("search");

            if (search != null && !search.trim().isEmpty()) {
                String query = search.trim().toLowerCase(Locale.ROOT);
                users = users.stream()
                        .filter(item ->
                                item.getName().toLowerCase(Locale.ROOT).contains(query)
                                || item.getEmail().toLowerCase(Locale.ROOT).contains(query)
                                || item.getRole().toLowerCase(Locale.ROOT).contains(query)
                                || Integer.toString(item.getUserId()).contains(query))
                        .collect(Collectors.toList());
            }

            request.setAttribute("user", user);
            request.setAttribute("users", users);
            request.setAttribute("search", search == null ? "" : search);

            Object message = session.getAttribute("adminMessage");
            if (message != null) {
                request.setAttribute("adminMessage", message);
                session.removeAttribute("adminMessage");
            }

            request.getRequestDispatcher("/admin/dashboard.jsp")
                    .forward(request, response);

        } catch (DatabaseException e) {
            throw new ServletException("Unable to load admin dashboard.", e);
        }
    }
}
