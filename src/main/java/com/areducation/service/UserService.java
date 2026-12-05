package com.areducation.service;

import com.areducation.dao.UserDAO;
import com.areducation.exception.AuthenticationException;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.User;
import com.areducation.util.PasswordUtil;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public User authenticate(
            String email,
            String password)
            throws AuthenticationException, DatabaseException {

        if (email == null || email.isBlank()) {
            throw new AuthenticationException(
                    "Email is required."
            );
        }

        if (password == null || password.isBlank()) {
            throw new AuthenticationException(
                    "Password is required."
            );
        }

        User user = userDAO.findByEmail(email.trim());

        if (user == null) {
            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new AuthenticationException(
                    "This account is inactive."
            );
        }

        if (!PasswordUtil.verify(password, user.getPassword())) {
            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        // Upgrade legacy plain-text passwords after successful verification.
        if (!PasswordUtil.isBCryptHash(user.getPassword())) {
            String upgradedHash = PasswordUtil.hash(password);
            if (!userDAO.changeManagedPassword(user.getUserId(), upgradedHash)) {
                throw new DatabaseException(
                        "Password migration failed. Please try logging in again."
                );
            }
        }

        return user;
    }

    public int register(
            String name,
            String email,
            String password,
            String role)
            throws ValidationException, DatabaseException {

        validateRegistration(
                name,
                email,
                password,
                role
        );

        String normalizedEmail =
                email.trim().toLowerCase();

        if (userDAO.emailExists(normalizedEmail)) {
            throw new ValidationException(
                    "Email is already registered."
            );
        }

        User user = createUser(
                name.trim(),
                normalizedEmail,
                PasswordUtil.hash(password),
                role
        );

        return userDAO.save(user);
    }

    private void validateRegistration(
            String name,
            String email,
            String password,
            String role)
            throws ValidationException {

        if (name == null || name.isBlank()) {
            throw new ValidationException(
                    "Name is required."
            );
        }

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "Email is required."
            );
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new ValidationException(
                    "Invalid email format."
            );
        }

        if (password == null || password.length() < 6) {
            throw new ValidationException(
                    "Password must contain at least 6 characters."
            );
        }

        if (!"STUDENT".equals(role)
                && !"TEACHER".equals(role)) {

            throw new ValidationException(
                    "Invalid registration role."
            );
        }
    }

    private User createUser(
            String name,
            String email,
            String password,
            String role) {

        return switch (role) {

            case "STUDENT" ->
                    new com.areducation.model.Student(
                            0,
                            name,
                            email,
                            password,
                            "ACTIVE"
                    );

            case "TEACHER" ->
                    new com.areducation.model.Teacher(
                            0,
                            name,
                            email,
                            password,
                            "ACTIVE"
                    );

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported role: " + role
                    );
        };
    }

    public void updateProfile(
            int userId,
            String name,
            String email,
            String password)
            throws ValidationException, DatabaseException {

        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required.");
        }

        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required.");
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new ValidationException("Enter a valid email address.");
        }

        if (password == null || password.length() < 6) {
            throw new ValidationException(
                    "Password must contain at least 6 characters."
            );
        }

        User user = userDAO.findById(userId);

        if (user == null) {
            throw new ValidationException("User account not found.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        User existing = userDAO.findByEmail(normalizedEmail);

        if (existing != null &&
                existing.getUserId() != userId) {

            throw new ValidationException(
                    "That email address is already registered."
            );
        }

        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPassword(PasswordUtil.hash(password));

        if (!userDAO.updateProfile(user)) {
            throw new ValidationException(
                    "Profile could not be updated."
            );
        }
    }

}
