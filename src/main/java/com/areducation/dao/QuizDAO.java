package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Quiz;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizDAO {


    public int create(Quiz quiz)
            throws DatabaseException {

        String sql =
                "INSERT INTO quizzes " +
                "(lesson_id, title, description, time_limit, passing_score) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, quiz.getLessonId());
            statement.setString(2, quiz.getTitle());
            statement.setString(3, quiz.getDescription());
            statement.setInt(4, quiz.getTimeLimit());
            statement.setDouble(5, quiz.getPassingScore());

            int affected = statement.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException(
                        "Quiz could not be created."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    quiz.setQuizId(id);
                    return id;
                }
            }

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to create quiz.",
                    e
            );
        }

        throw new DatabaseException(
                "Quiz was created but its ID could not be retrieved."
        );
    }

    public boolean update(Quiz quiz)
            throws DatabaseException {

        String sql =
                "UPDATE quizzes " +
                "SET title = ?, description = ?, " +
                "time_limit = ?, passing_score = ? " +
                "WHERE quiz_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, quiz.getTitle());
            statement.setString(2, quiz.getDescription());
            statement.setInt(3, quiz.getTimeLimit());
            statement.setDouble(4, quiz.getPassingScore());
            statement.setInt(5, quiz.getQuizId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to update quiz.",
                    e
            );
        }
    }

    public boolean delete(int quizId)
            throws DatabaseException {

        String sql =
                "DELETE FROM quizzes WHERE quiz_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, quizId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to delete quiz.",
                    e
            );
        }
    }

    public Quiz findById(int quizId) throws DatabaseException {

        String sql = """
                SELECT quiz_id, lesson_id, title, description,
                       time_limit, passing_score
                FROM quizzes
                WHERE quiz_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapQuiz(rs);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find quiz.", e);
        }

        return null;
    }

    public List<Quiz> findByLesson(int lessonId)
            throws DatabaseException {

        String sql = """
                SELECT quiz_id, lesson_id, title, description,
                       time_limit, passing_score
                FROM quizzes
                WHERE lesson_id = ?
                ORDER BY quiz_id
                """;

        List<Quiz> quizzes = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, lessonId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    quizzes.add(mapQuiz(rs));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find quizzes for lesson.", e);
        }

        return quizzes;
    }

    public List<Quiz> findAll() throws DatabaseException {

        String sql = """
                SELECT quiz_id, lesson_id, title, description,
                       time_limit, passing_score
                FROM quizzes
                ORDER BY quiz_id
                """;

        List<Quiz> quizzes = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                quizzes.add(mapQuiz(rs));
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve quizzes.", e);
        }

        return quizzes;
    }

    private Quiz mapQuiz(ResultSet rs) throws SQLException {

        Quiz quiz = new Quiz();

        quiz.setQuizId(rs.getInt("quiz_id"));
        quiz.setLessonId(rs.getInt("lesson_id"));
        quiz.setTitle(rs.getString("title"));
        quiz.setDescription(rs.getString("description"));
        quiz.setTimeLimit(rs.getInt("time_limit"));
        quiz.setPassingScore(rs.getInt("passing_score"));

        return quiz;
    }
}
