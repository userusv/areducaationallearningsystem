package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Lesson;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LessonDAO {

    public Lesson findById(int lessonId) throws DatabaseException {

        String sql = """
                SELECT lesson_id, course_id, title, description,
                       content, sequence_no, created_at
                FROM lessons
                WHERE lesson_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, lessonId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapLesson(rs);
                }

                return null;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find lesson.",
                    e
            );
        }
    }

    public List<Lesson> findByCourse(int courseId)
            throws DatabaseException {

        String sql = """
                SELECT lesson_id, course_id, title, description,
                       content, sequence_no, created_at
                FROM lessons
                WHERE course_id = ?
                ORDER BY sequence_no
                """;

        List<Lesson> lessons = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    lessons.add(mapLesson(rs));
                }
            }

            return lessons;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find lessons.",
                    e
            );
        }
    }

    public int save(Lesson lesson) throws DatabaseException {

        String sql = """
                INSERT INTO lessons
                    (course_id, title, description, content, sequence_no)
                VALUES
                    (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(1, lesson.getCourseId());
            statement.setString(2, lesson.getTitle());
            statement.setString(3, lesson.getDescription());
            statement.setString(4, lesson.getContent());
            statement.setInt(5, lesson.getSequenceNo());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Creating lesson failed."
                );
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new DatabaseException(
                        "Creating lesson failed: no ID returned."
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to create lesson.",
                    e
            );
        }
    }

    public void update(Lesson lesson) throws DatabaseException {

        String sql = """
                UPDATE lessons
                SET title = ?,
                    description = ?,
                    content = ?,
                    sequence_no = ?
                WHERE lesson_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, lesson.getTitle());
            statement.setString(2, lesson.getDescription());
            statement.setString(3, lesson.getContent());
            statement.setInt(4, lesson.getSequenceNo());
            statement.setInt(5, lesson.getLessonId());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Lesson not found or no changes were made."
                );
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to update lesson.",
                    e
            );
        }
    }

    private Lesson mapLesson(ResultSet rs) throws SQLException {

        Lesson lesson = new Lesson();

        lesson.setLessonId(rs.getInt("lesson_id"));
        lesson.setCourseId(rs.getInt("course_id"));
        lesson.setTitle(rs.getString("title"));
        lesson.setDescription(rs.getString("description"));
        lesson.setContent(rs.getString("content"));
        lesson.setSequenceNo(rs.getInt("sequence_no"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            lesson.setCreatedAt(timestamp.toLocalDateTime());
        }

        return lesson;
    }
}
