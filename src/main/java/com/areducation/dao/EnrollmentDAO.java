package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.Enrollment;
import com.areducation.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public Enrollment findByStudentAndCourse(int studentId, int courseId)
            throws DatabaseException {

        String sql = """
                SELECT enrollment_id, student_id, course_id, enrolled_at, status
                FROM enrollments
                WHERE student_id = ? AND course_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return mapEnrollment(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to find enrollment.", e);
        }
    }

    public int create(int studentId, int courseId)
            throws DatabaseException {

        String sql = """
                INSERT INTO enrollments (student_id, course_id, status)
                VALUES (?, ?, 'ACTIVE')
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Enrollment was created without an ID.");

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatabaseException(
                    "Student is already enrolled in this course.", e);

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to create enrollment.", e);
        }
    }

    public void updateStatus(int enrollmentId, String status)
            throws DatabaseException {

        String sql = """
                UPDATE enrollments
                SET status = ?
                WHERE enrollment_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, enrollmentId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to update enrollment status.", e);
        }
    }

    public List<Enrollment> findByStudent(int studentId)
            throws DatabaseException {

        String sql = """
                SELECT enrollment_id, student_id, course_id, enrolled_at, status
                FROM enrollments
                WHERE student_id = ?
                ORDER BY enrolled_at DESC, enrollment_id DESC
                """;

        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapEnrollment(rs));
                }
            }

            return enrollments;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to retrieve student enrollments.", e);
        }
    }

    public boolean isActive(int studentId, int courseId)
            throws DatabaseException {

        String sql = """
                SELECT 1
                FROM enrollments
                WHERE student_id = ?
                  AND course_id = ?
                  AND status = 'ACTIVE'
                LIMIT 1
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, courseId);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to check course enrollment.", e);
        }
    }

    private Enrollment mapEnrollment(ResultSet rs)
            throws SQLException {

        Enrollment enrollment = new Enrollment();

        enrollment.setEnrollmentId(
                rs.getInt("enrollment_id"));

        enrollment.setStudentId(
                rs.getInt("student_id"));

        enrollment.setCourseId(
                rs.getInt("course_id"));

        enrollment.setEnrolledAt(
                rs.getTimestamp("enrolled_at"));

        enrollment.setStatus(
                rs.getString("status"));

        return enrollment;
    }
}
