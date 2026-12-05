package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Question;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {


    public int create(Question question)
            throws DatabaseException {

        String sql =
                "INSERT INTO questions " +
                "(quiz_id, question_text, marks) " +
                "VALUES (?, ?, ?)";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, question.getQuizId());
            statement.setString(2, question.getQuestionText());
            statement.setInt(3, question.getMarks());

            int affected = statement.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException(
                        "Question could not be created."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    question.setQuestionId(id);
                    return id;
                }
            }

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to create question.",
                    e
            );
        }

        throw new DatabaseException(
                "Question was created but its ID could not be retrieved."
        );
    }

    public boolean update(Question question)
            throws DatabaseException {

        String sql =
                "UPDATE questions " +
                "SET question_text = ?, marks = ? " +
                "WHERE question_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, question.getQuestionText());
            statement.setInt(2, question.getMarks());
            statement.setInt(3, question.getQuestionId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to update question.",
                    e
            );
        }
    }

    public boolean delete(int questionId)
            throws DatabaseException {

        String sql =
                "DELETE FROM questions WHERE question_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, questionId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to delete question.",
                    e
            );
        }
    }

    public Question findById(int questionId)
            throws DatabaseException {

        String sql = """
                SELECT question_id, quiz_id, question_text, marks
                FROM questions
                WHERE question_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, questionId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapQuestion(rs);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find question.", e);
        }

        return null;
    }

    public List<Question> findByQuiz(int quizId)
            throws DatabaseException {

        String sql = """
                SELECT question_id, quiz_id, question_text, marks
                FROM questions
                WHERE quiz_id = ?
                ORDER BY question_id
                """;

        List<Question> questions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quizId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    questions.add(mapQuestion(rs));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find quiz questions.", e);
        }

        return questions;
    }

    private Question mapQuestion(ResultSet rs)
            throws SQLException {

        Question question = new Question();

        question.setQuestionId(rs.getInt("question_id"));
        question.setQuizId(rs.getInt("quiz_id"));
        question.setQuestionText(rs.getString("question_text"));
        question.setMarks(rs.getInt("marks"));

        return question;
    }
}
