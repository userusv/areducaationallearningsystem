package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Course;
import com.areducation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    private static final String FIND_BY_ID =
            "SELECT course_id, title, description, subject, " +
            "teacher_id, status, image_url, created_at " +
            "FROM courses WHERE course_id = ?";

    private static final String FIND_BY_TEACHER =
            "SELECT course_id, title, description, subject, " +
            "teacher_id, status, image_url, created_at " +
            "FROM courses WHERE teacher_id = ? " +
            "ORDER BY course_id";

    private static final String FIND_PUBLISHED =
            "SELECT course_id, title, description, subject, " +
            "teacher_id, status, image_url, created_at " +
            "FROM courses WHERE status = 'PUBLISHED' " +
            "ORDER BY course_id";

    private static final String FIND_ALL =
            "SELECT course_id, title, description, subject, " +
            "teacher_id, status, image_url, created_at " +
            "FROM courses ORDER BY course_id";


    public int create(Course course)
            throws DatabaseException {

        String sql =
                "INSERT INTO courses " +
                "(title, description, subject, teacher_id, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, course.getTitle());
            statement.setString(2, course.getDescription());
            statement.setString(3, course.getSubject());
            statement.setInt(4, course.getTeacherId());
            statement.setString(5, course.getStatus());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Course could not be created."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    course.setCourseId(generatedId);
                    return generatedId;
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to create course.",
                    e
            );
        }

        throw new DatabaseException(
                "Course was created but its ID could not be retrieved."
        );
    }


    public boolean update(Course course)
            throws DatabaseException {

        String sql =
                "UPDATE courses " +
                "SET title = ?, description = ?, subject = ?, status = ? " +
                "WHERE course_id = ? AND teacher_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, course.getTitle());
            statement.setString(2, course.getDescription());
            statement.setString(3, course.getSubject());
            statement.setString(4, course.getStatus());
            statement.setInt(5, course.getCourseId());
            statement.setInt(6, course.getTeacherId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to update course.",
                    e
            );
        }
    }


    public boolean archive(
            int courseId,
            int teacherId)
            throws DatabaseException {

        String sql =
                "UPDATE courses " +
                "SET status = 'ARCHIVED' " +
                "WHERE course_id = ? AND teacher_id = ?";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);
            statement.setInt(2, teacherId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to archive course.",
                    e
            );
        }
    }

    public Course findById(int courseId)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, courseId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapCourse(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find course.",
                    e
            );
        }

        return null;
    }

    public List<Course> findByTeacher(int teacherId)
            throws DatabaseException {

        List<Course> courses = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_TEACHER)) {

            statement.setInt(1, teacherId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {
                    courses.add(mapCourse(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve teacher courses.",
                    e
            );
        }

        return courses;
    }

    public List<Course> findPublished()
            throws DatabaseException {

        List<Course> courses = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_PUBLISHED);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                courses.add(mapCourse(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve published courses.",
                    e
            );
        }

        return courses;
    }

    public List<Course> findAll()
            throws DatabaseException {

        List<Course> courses = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_ALL);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                courses.add(mapCourse(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve courses.",
                    e
            );
        }

        return courses;
    }

    private Course mapCourse(ResultSet resultSet)
            throws SQLException {

        Course course = new Course();

        course.setCourseId(
                resultSet.getInt("course_id")
        );

        course.setTitle(
                resultSet.getString("title")
        );

        course.setDescription(
                resultSet.getString("description")
        );

        course.setSubject(
                resultSet.getString("subject")
        );

        course.setTeacherId(
                resultSet.getInt("teacher_id")
        );

        course.setStatus(
                resultSet.getString("status")
        );

        if (resultSet.getTimestamp("created_at") != null) {
            course.setCreatedAt(
                    resultSet.getTimestamp("created_at")
                            .toLocalDateTime()
            );
        }

        String imageUrl = resultSet.getString("image_url");
        if (imageUrl != null) {
            course.setImageUrl(imageUrl);
        }

        return course;
    }
}
