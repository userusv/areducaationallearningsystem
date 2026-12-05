package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Admin;
import com.areducation.model.Student;
import com.areducation.model.Teacher;
import com.areducation.model.User;
import com.areducation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private static final String FIND_BY_ID =
            "SELECT user_id, name, email, password, role, status " +
            "FROM users WHERE user_id = ?";

    private static final String FIND_BY_EMAIL =
            "SELECT user_id, name, email, password, role, status " +
            "FROM users WHERE email = ?";

    private static final String FIND_ALL =
            "SELECT user_id, name, email, password, role, status " +
            "FROM users ORDER BY user_id";

    private static final String INSERT =
            "INSERT INTO users " +
            "(name, email, password, role, status) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String EMAIL_EXISTS =
            "SELECT COUNT(*) FROM users WHERE email = ?";

    public User findById(int userId)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find user by ID.",
                    e
            );
        }

        return null;
    }

    public User findByEmail(String email)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_EMAIL)) {

            statement.setString(1, email);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find user by email.",
                    e
            );
        }

        return null;
    }

    public List<User> findAll()
            throws DatabaseException {

        List<User> users = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve users.",
                    e
            );
        }

        return users;
    }

    public int save(User user)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             INSERT,
                             java.sql.Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole());
            statement.setString(5, user.getStatus());

            statement.executeUpdate();

            try (ResultSet generatedKeys =
                         statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to save user.",
                    e
            );
        }

        return -1;
    }

    public boolean emailExists(String email)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(EMAIL_EXISTS)) {

            statement.setString(1, email);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to check email.",
                    e
            );
        }

        return false;
    }


    public boolean updateProfile(User user) throws DatabaseException {

        String sql =
                "UPDATE users " +
                "SET name = ?, email = ?, password = ? " +
                "WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, user.getName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setInt(4, user.getUserId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update user profile.",
                    e
            );
        }
    }


    public boolean updateManagedUser(int userId, String name, String email)
            throws DatabaseException {
        String sql = "UPDATE users SET name = ?, email = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setInt(3, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new DatabaseException("That email address is already in use.", e);
            }
            throw new DatabaseException("Unable to update user details.", e);
        }
    }

    public boolean changeManagedPassword(int userId, String password)
            throws DatabaseException {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, password);
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Unable to change the password.", e);
        }
    }

    public boolean updateManagedStatus(int userId, String newStatus)
            throws DatabaseException {
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) {
            throw new DatabaseException("Invalid account status.");
        }

        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String role;
                String currentStatus;

                try (PreparedStatement lock = connection.prepareStatement(
                        "SELECT role, status FROM users WHERE user_id = ? FOR UPDATE")) {
                    lock.setInt(1, userId);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }
                        role = rs.getString("role");
                        currentStatus = rs.getString("status");
                    }
                }

                if ("ADMIN".equals(role)
                        && "ACTIVE".equals(currentStatus)
                        && "INACTIVE".equals(newStatus)) {
                    try (PreparedStatement count = connection.prepareStatement(
                            "SELECT COUNT(*) FROM users WHERE role = 'ADMIN' AND status = 'ACTIVE'");
                         ResultSet rs = count.executeQuery()) {
                        if (rs.next() && rs.getInt(1) <= 1) {
                            connection.rollback();
                            throw new DatabaseException(
                                    "The last active administrator cannot be deactivated.");
                        }
                    }
                }

                try (PreparedStatement update = connection.prepareStatement(sql)) {
                    update.setString(1, newStatus);
                    update.setInt(2, userId);
                    boolean changed = update.executeUpdate() > 0;
                    connection.commit();
                    return changed;
                }
            } catch (DatabaseException | SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                if (e instanceof DatabaseException de) {
                    throw de;
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // The connection is closed by try-with-resources.
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Unable to update account status.", e);
        }
    }


    public boolean deleteManagedUser(int userId, int currentAdminId)
            throws DatabaseException {
        if (userId == currentAdminId) {
            throw new DatabaseException("You cannot delete your own administrator account.");
        }

        String[] checks = {
            "SELECT COUNT(*) FROM activity_logs WHERE student_id = ?",
            "SELECT COUNT(*) FROM courses WHERE teacher_id = ?",
            "SELECT COUNT(*) FROM enrollments WHERE student_id = ?",
            "SELECT COUNT(*) FROM quiz_attempts WHERE student_id = ?",
            "SELECT COUNT(*) FROM student_progress WHERE student_id = ?"
        };

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                String role;
                String status;

                try (PreparedStatement lock = connection.prepareStatement(
                        "SELECT role, status FROM users WHERE user_id = ? FOR UPDATE")) {
                    lock.setInt(1, userId);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }
                        role = rs.getString("role");
                        status = rs.getString("status");
                    }
                }

                if ("ADMIN".equals(role) && "ACTIVE".equals(status)) {
                    try (PreparedStatement admins = connection.prepareStatement(
                            "SELECT COUNT(*) FROM users WHERE role = 'ADMIN' AND status = 'ACTIVE'");
                         ResultSet rs = admins.executeQuery()) {
                        if (rs.next() && rs.getInt(1) <= 1) {
                            connection.rollback();
                            throw new DatabaseException(
                                    "Cannot delete the last active administrator.");
                        }
                    }
                }

                for (String sql : checks) {
                    try (PreparedStatement check = connection.prepareStatement(sql)) {
                        check.setInt(1, userId);
                        try (ResultSet rs = check.executeQuery()) {
                            if (rs.next() && rs.getLong(1) > 0) {
                                connection.rollback();
                                throw new DatabaseException(
                                        "Deletion blocked: this user has linked learning records. "
                                        + "Deactivate the account instead to preserve its history.");
                            }
                        }
                    }
                }

                try (PreparedStatement delete = connection.prepareStatement(
                        "DELETE FROM users WHERE user_id = ?")) {
                    delete.setInt(1, userId);
                    boolean deleted = delete.executeUpdate() == 1;
                    connection.commit();
                    return deleted;
                }
            } catch (SQLException | DatabaseException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                if (e instanceof DatabaseException de) {
                    throw de;
                }
                throw e;
            } finally {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // Connection closes after this method.
                }
            }
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new DatabaseException(
                        "Deletion blocked by a database relationship. Deactivate the account instead.", e);
            }
            throw new DatabaseException("Unable to delete user.", e);
        }
    }

    private User mapUser(ResultSet resultSet)
            throws SQLException {

        int userId = resultSet.getInt("user_id");
        String name = resultSet.getString("name");
        String email = resultSet.getString("email");
        String password = resultSet.getString("password");
        String role = resultSet.getString("role");
        String status = resultSet.getString("status");

        return switch (role) {

            case "STUDENT" ->
                    new Student(
                            userId,
                            name,
                            email,
                            password,
                            status
                    );

            case "TEACHER" ->
                    new Teacher(
                            userId,
                            name,
                            email,
                            password,
                            status
                    );

            case "ADMIN" ->
                    new Admin(
                            userId,
                            name,
                            email,
                            password,
                            status
                    );

            default ->
                    throw new SQLException(
                            "Unknown user role: " + role
                    );
        };
    }
}
