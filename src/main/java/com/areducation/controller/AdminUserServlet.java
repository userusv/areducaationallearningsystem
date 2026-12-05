package com.areducation.controller;

import com.areducation.dao.UserDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.model.Student;
import com.areducation.model.Teacher;
import com.areducation.model.User;
import com.areducation.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);

        if (session == null || !(session.getAttribute("user") instanceof User)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String action = request.getParameter("action");
        String message;

        try {
            if ("create".equals(action)) {
                message = createUser(request);
            } else if ("edit".equals(action)) {
                message = editUser(request);
            } else if ("status".equals(action)) {
                message = changeStatus(request);
            } else if ("password".equals(action)) {
                message = changePassword(request);
            } else if ("delete".equals(action)) {
                User currentAdmin = (User) session.getAttribute("user");
                int targetId = parseId(request);
                if (!"ADMIN".equals(currentAdmin.getRole())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                if (!userDAO.deleteManagedUser(targetId, currentAdmin.getUserId())) {
                    message = "User not found; nothing was deleted.";
                } else {
                    message = "User permanently deleted.";
                }
            } else {
                message = "Unknown admin action.";
            }
        } catch (DatabaseException e) {
            message = e.getMessage() == null
                    ? "The operation could not be completed."
                    : e.getMessage();
            getServletContext().log("Admin user-management action failed.", e);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }

        session.setAttribute("adminMessage", message);
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }

    private String createUser(HttpServletRequest request)
            throws DatabaseException {
        String name = required(request, "name");
        String email = required(request, "email").toLowerCase();
        String password = required(request, "password");
        String role = required(request, "role");

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (userDAO.emailExists(email)) {
            throw new IllegalArgumentException("That email address is already registered.");
        }

        User newUser;
        if ("STUDENT".equals(role)) {
            newUser = new Student(0, name, email, password, "ACTIVE");
        } else if ("TEACHER".equals(role)) {
            newUser = new Teacher(0, name, email, password, "ACTIVE");
        } else {
            throw new IllegalArgumentException(
                    "Only student and teacher accounts can be created here.");
        }

        userDAO.save(newUser);
        return role + " account created successfully.";
    }

    private String editUser(HttpServletRequest request)
            throws DatabaseException {
        int id = parseId(request);
        String name = required(request, "name");
        String email = required(request, "email").toLowerCase();

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        User existing = userDAO.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("User not found.");
        }
        if (userDAO.emailExists(email) && !email.equalsIgnoreCase(existing.getEmail())) {
            throw new IllegalArgumentException("That email address is already in use.");
        }

        if (!userDAO.updateManagedUser(id, name, email)) {
            throw new IllegalArgumentException("No user details were changed.");
        }
        return "User details updated.";
    }

    private String changeStatus(HttpServletRequest request)
            throws DatabaseException {
        int id = parseId(request);
        String status = required(request, "status");

        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new IllegalArgumentException("Invalid account status.");
        }
        if (!userDAO.updateManagedStatus(id, status)) {
            throw new IllegalArgumentException("User not found.");
        }
        return "Account status updated to " + status + ".";
    }

    private String changePassword(HttpServletRequest request)
            throws DatabaseException {
        int id = parseId(request);
        String password = required(request, "password");

        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters.");
        }
        if (!userDAO.changeManagedPassword(id, PasswordUtil.hash(password))) {
            throw new IllegalArgumentException("User not found.");
        }
        return "Password changed successfully.";
    }

    private int parseId(HttpServletRequest request) {
        try {
            int id = Integer.parseInt(required(request, "userId"));
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    private String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Please complete all required fields.");
        }
        return value.trim();
    }
}
