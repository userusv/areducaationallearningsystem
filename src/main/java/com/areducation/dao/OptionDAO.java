package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Option;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OptionDAO {


    public int create(Option option)
            throws DatabaseException {

        String sql =
                "INSERT INTO options " +
                "(question_id, option_text, is_correct) " +
                "VALUES (?, ?, ?)";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, option.getQuestionId());
            statement.setString(2, option.getOptionText());
            statement.setBoolean(3, option.isCorrect());

            int affected = statement.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException(
                        "Option could not be created."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    option.setOptionId(id);
                    return id;
                }
            }

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to create option.",
                    e
            );
        }

        throw new DatabaseException(
                "Option was created but its ID could not be retrieved."
        );
    }

    public boolean update(Option option)
            throws DatabaseException {

        String sql =
                "UPDATE options " +
                "SET option_text = ?, is_correct = ? " +
                "WHERE option_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, option.getOptionText());
            statement.setBoolean(2, option.isCorrect());
            statement.setInt(3, option.getOptionId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to update option.",
                    e
            );
        }
    }

    public boolean delete(int optionId)
            throws DatabaseException {

        String sql =
                "DELETE FROM options WHERE option_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, optionId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to delete option.",
                    e
            );
        }
    }

    public boolean clearCorrectOptions(int questionId)
            throws DatabaseException {

        String sql =
                "UPDATE options " +
                "SET is_correct = FALSE " +
                "WHERE question_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, questionId);

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Failed to reset correct options.",
                    e
            );
        }
    }

    public List<Option> findByQuestion(int questionId)
            throws DatabaseException {

        String sql = """
                SELECT option_id, question_id, option_text, is_correct
                FROM options
                WHERE question_id = ?
                ORDER BY option_id
                """;

        List<Option> options = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, questionId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    options.add(mapOption(rs));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find question options.", e);
        }

        return options;
    }

    private Option mapOption(ResultSet rs)
            throws SQLException {

        Option option = new Option();

        option.setOptionId(rs.getInt("option_id"));
        option.setQuestionId(rs.getInt("question_id"));
        option.setOptionText(rs.getString("option_text"));
        option.setCorrect(rs.getBoolean("is_correct"));

        return option;
    }
}
