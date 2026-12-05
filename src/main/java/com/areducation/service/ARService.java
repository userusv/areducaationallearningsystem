package com.areducation.service;

import com.areducation.dao.ARResourceDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.ARResource;

import java.util.List;

public class ARService {

    private final ARResourceDAO arResourceDAO;

    public ARService() {
        arResourceDAO = new ARResourceDAO();
    }

    public ARResource getARResource(int arId)
            throws DatabaseException, ValidationException {

        if (arId <= 0) {
            throw new ValidationException(
                    "Invalid AR resource ID."
            );
        }

        return arResourceDAO.findById(arId);
    }

    public List<ARResource> getResourcesByLesson(int lessonId)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0) {
            throw new ValidationException(
                    "Invalid lesson ID."
            );
        }

        return arResourceDAO.findByLesson(lessonId);
    }

    public List<ARResource> getPublishedResources()
            throws DatabaseException {

        return arResourceDAO.findPublished();
    }

    public int createResource(
            int lessonId,
            String title,
            String description,
            String markerCode,
            String resourceType,
            String resourceUrl,
            String instructions,
            String status)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0) {
            throw new ValidationException(
                    "Invalid lesson ID."
            );
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException(
                    "AR resource title is required."
            );
        }

        if (markerCode == null || markerCode.trim().isEmpty()) {
            throw new ValidationException(
                    "Marker code is required."
            );
        }

        if (resourceType == null
                || resourceType.trim().isEmpty()) {

            throw new ValidationException(
                    "Resource type is required."
            );
        }

        if (!resourceType.equals("IMAGE")
                && !resourceType.equals("MODEL_3D")
                && !resourceType.equals("VIDEO")
                && !resourceType.equals("WEB_AR")) {

            throw new ValidationException(
                    "Invalid resource type."
            );
        }

        if (status == null || status.trim().isEmpty()) {
            status = "DRAFT";
        }

        if (!status.equals("DRAFT")
                && !status.equals("PUBLISHED")
                && !status.equals("ARCHIVED")) {

            throw new ValidationException(
                    "Invalid resource status."
            );
        }

        ARResource resource = new ARResource();

        resource.setLessonId(lessonId);
        resource.setTitle(title.trim());
        resource.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );
        resource.setMarkerCode(markerCode.trim());
        resource.setResourceType(resourceType);
        resource.setResourceUrl(
                resourceUrl == null
                        ? ""
                        : resourceUrl.trim()
        );
        resource.setInstructions(
                instructions == null
                        ? ""
                        : instructions.trim()
        );
        resource.setStatus(status);

        return arResourceDAO.save(resource);
    }
}
