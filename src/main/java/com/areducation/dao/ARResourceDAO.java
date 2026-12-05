package com.areducation.dao;

import com.areducation.exception.DatabaseException;
import com.areducation.model.ARResource;
import com.areducation.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ARResourceDAO {

    private static final String FIND_BY_ID =
            "SELECT ar_id, lesson_id, title, description, " +
            "marker_code, resource_type, resource_url, " +
            "instructions, status, created_at " +
            "FROM ar_resources WHERE ar_id = ?";

    private static final String FIND_BY_LESSON =
            "SELECT ar_id, lesson_id, title, description, " +
            "marker_code, resource_type, resource_url, " +
            "instructions, status, created_at " +
            "FROM ar_resources WHERE lesson_id = ? " +
            "ORDER BY ar_id";

    private static final String FIND_PUBLISHED =
            "SELECT ar_id, lesson_id, title, description, " +
            "marker_code, resource_type, resource_url, " +
            "instructions, status, created_at " +
            "FROM ar_resources WHERE status = 'PUBLISHED' " +
            "ORDER BY ar_id";

    public ARResource findById(int arId)
            throws DatabaseException {

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_ID)) {

            statement.setInt(1, arId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResource(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to find AR resource.",
                    e
            );
        }

        return null;
    }

    public List<ARResource> findByLesson(int lessonId)
            throws DatabaseException {

        List<ARResource> resources = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_BY_LESSON)) {

            statement.setInt(1, lessonId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {
                    resources.add(mapResource(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve AR resources.",
                    e
            );
        }

        return resources;
    }

    public List<ARResource> findPublished()
            throws DatabaseException {

        List<ARResource> resources = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_PUBLISHED);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {
                resources.add(mapResource(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Unable to retrieve published AR resources.",
                    e
            );
        }

        return resources;
    }

    public int save(ARResource resource)
            throws DatabaseException {

        String sql =
                "INSERT INTO ar_resources " +
                "(lesson_id, title, description, marker_code, " +
                "resource_type, resource_url, instructions, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(
                    1,
                    resource.getLessonId()
            );

            statement.setString(
                    2,
                    resource.getTitle()
            );

            statement.setString(
                    3,
                    resource.getDescription()
            );

            statement.setString(
                    4,
                    resource.getMarkerCode()
            );

            statement.setString(
                    5,
                    resource.getResourceType()
            );

            statement.setString(
                    6,
                    resource.getResourceUrl()
            );

            statement.setString(
                    7,
                    resource.getInstructions()
            );

            statement.setString(
                    8,
                    resource.getStatus()
            );

            int affectedRows =
                    statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DatabaseException(
                        "Creating AR resource failed."
                );
            }

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new DatabaseException(
                    "Creating AR resource failed: " +
                    "no generated ID returned."
            );

        } catch (SQLException e) {

            throw new DatabaseException(
                    "Unable to create AR resource.",
                    e
            );
        }
    }

    private ARResource mapResource(ResultSet resultSet)
            throws SQLException {

        ARResource resource = new ARResource();

        resource.setArId(
                resultSet.getInt("ar_id")
        );

        resource.setLessonId(
                resultSet.getInt("lesson_id")
        );

        resource.setTitle(
                resultSet.getString("title")
        );

        resource.setDescription(
                resultSet.getString("description")
        );

        resource.setMarkerCode(
                resultSet.getString("marker_code")
        );

        resource.setResourceType(
                resultSet.getString("resource_type")
        );

        resource.setResourceUrl(
                resultSet.getString("resource_url")
        );

        resource.setInstructions(
                resultSet.getString("instructions")
        );

        resource.setStatus(
                resultSet.getString("status")
        );

        if (resultSet.getTimestamp("created_at") != null) {
            resource.setCreatedAt(
                    resultSet.getTimestamp("created_at")
                            .toLocalDateTime()
            );
        }

        return resource;
    }
}
