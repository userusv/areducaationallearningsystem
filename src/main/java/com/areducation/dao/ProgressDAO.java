package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Progress;
import com.areducation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ProgressDAO {

    private static final String FIND_BY_STUDENT_AND_LESSON =
            "SELECT progress_id, student_id, lesson_id, " +
            "completion_percentage, status, last_accessed " +
            "FROM student_progress " +
            "WHERE student_id = ? AND lesson_id = ?";

    private static final String FIND_BY_STUDENT =
            "SELECT progress_id, student_id, lesson_id, " +
            "completion_percentage, status, last_accessed " +
            "FROM student_progress " +
            "WHERE student_id = ? " +
            "ORDER BY lesson_id";

    private static final String INSERT =
            "INSERT INTO student_progress " +
            "(student_id, lesson_id, completion_percentage, status, last_accessed) " +
            "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";

    private static final String UPDATE =
            "UPDATE student_progress " +
            "SET completion_percentage = ?, " +
            "status = ?, " +
            "last_accessed = CURRENT_TIMESTAMP " +
            "WHERE student_id = ? AND lesson_id = ?";

    public Progress findByStudentAndLesson(
            int studentId,
            int lessonId)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             FIND_BY_STUDENT_AND_LESSON)) {

            statement.setInt(1, studentId);
            statement.setInt(2, lessonId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapProgress(resultSet);
                }
            }

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to find student progress.",
                    e
            );
        }

        return null;
    }

    public List<Progress> findByStudent(int studentId)
            throws DatabaseException {

        List<Progress> progressList =
                new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_STUDENT)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {
                    progressList.add(
                            mapProgress(resultSet)
                    );
                }
            }

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to retrieve student progress.",
                    e
            );
        }

        return progressList;
    }

    public int save(Progress progress)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             INSERT,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(
                    1,
                    progress.getStudentId()
            );

            statement.setInt(
                    2,
                    progress.getLessonId()
            );

            statement.setDouble(
                    3,
                    progress.getCompletionPercentage()
            );

            statement.setString(
                    4,
                    progress.getStatus()
            );

            int affectedRows =
                    statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Creating student progress failed."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Creating student progress failed: " +
                    "no generated ID returned."
            );

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to create student progress.",
                    e
            );
        }
    }

    public boolean update(Progress progress)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(UPDATE)) {

            statement.setDouble(
                    1,
                    progress.getCompletionPercentage()
            );

            statement.setString(
                    2,
                    progress.getStatus()
            );

            statement.setInt(
                    3,
                    progress.getStudentId()
            );

            statement.setInt(
                    4,
                    progress.getLessonId()
            );

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to update student progress.",
                    e
            );
        }
    }

    private Progress mapProgress(
            ResultSet resultSet)
            throws SQLException {

        Progress progress = new Progress();

        progress.setProgressId(
                resultSet.getInt("progress_id")
        );

        progress.setStudentId(
                resultSet.getInt("student_id")
        );

        progress.setLessonId(
                resultSet.getInt("lesson_id")
        );

        progress.setCompletionPercentage(
                resultSet.getDouble(
                        "completion_percentage"
                )
        );

        progress.setStatus(
                resultSet.getString("status")
        );

        Timestamp timestamp =
                resultSet.getTimestamp("last_accessed");

        if (timestamp != null) {
            progress.setLastAccessed(
                    timestamp.toLocalDateTime()
            );
        }

        return progress;
    }
}
