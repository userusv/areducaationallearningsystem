package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuizAttemptDAO {

    public int save(
            int quizId,
            int studentId,
            int score,
            double percentage) throws DatabaseException {

        String sql = """
                INSERT INTO quiz_attempts
                    (quiz_id, student_id, score, percentage)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, quizId);
            statement.setInt(2, studentId);
            statement.setInt(3, score);
            statement.setDouble(4, percentage);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to save quiz attempt.", e);
        }

        return 0;
    }

    public List<QuizAttemptRecord> findByStudent(int studentId)
            throws DatabaseException {

        String sql = """
                SELECT attempt_id, quiz_id, student_id,
                       score, percentage, attempted_at
                FROM quiz_attempts
                WHERE student_id = ?
                ORDER BY attempted_at DESC
                """;

        List<QuizAttemptRecord> attempts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    QuizAttemptRecord record =
                            new QuizAttemptRecord();

                    record.setAttemptId(
                            rs.getInt("attempt_id"));

                    record.setQuizId(
                            rs.getInt("quiz_id"));

                    record.setStudentId(
                            rs.getInt("student_id"));

                    record.setScore(
                            rs.getInt("score"));

                    record.setPercentage(
                            rs.getDouble("percentage"));

                    record.setAttemptedAt(
                            rs.getTimestamp("attempted_at")
                                    .toLocalDateTime());

                    attempts.add(record);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve quiz attempts.", e);
        }

        return attempts;
    }

    public static class QuizAttemptRecord {

        private int attemptId;
        private int quizId;
        private int studentId;
        private int score;
        private double percentage;
        private java.time.LocalDateTime attemptedAt;

        public int getAttemptId() {
            return attemptId;
        }

        public void setAttemptId(int attemptId) {
            this.attemptId = attemptId;
        }

        public int getQuizId() {
            return quizId;
        }

        public void setQuizId(int quizId) {
            this.quizId = quizId;
        }

        public int getStudentId() {
            return studentId;
        }

        public void setStudentId(int studentId) {
            this.studentId = studentId;
        }

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }

        public double getPercentage() {
            return percentage;
        }

        public void setPercentage(double percentage) {
            this.percentage = percentage;
        }

        public java.time.LocalDateTime getAttemptedAt() {
            return attemptedAt;
        }

        public void setAttemptedAt(
                java.time.LocalDateTime attemptedAt) {
            this.attemptedAt = attemptedAt;
        }
    }
}
