package com.areducation.service;

import com.areducation.dao.ProgressDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Progress;

import java.util.List;

public class ProgressService {

    private final ProgressDAO progressDAO;

    public ProgressService() {
        progressDAO = new ProgressDAO();
    }

    public Progress getProgress(
            int studentId,
            int lessonId)
            throws DatabaseException, ValidationException {

        validateIds(studentId, lessonId);

        return progressDAO.findByStudentAndLesson(
                studentId,
                lessonId
        );
    }

    public List<Progress> getStudentProgress(
            int studentId)
            throws DatabaseException, ValidationException {

        if (studentId <= 0) {
            throw new ValidationException(
                    "Invalid student ID."
            );
        }

        return progressDAO.findByStudent(studentId);
    }

    public void updateProgress(
            int studentId,
            int lessonId,
            double completionPercentage)
            throws DatabaseException, ValidationException {

        validateIds(studentId, lessonId);

        if (completionPercentage < 0
                || completionPercentage > 100) {

            throw new ValidationException(
                    "Completion percentage must be between 0 and 100."
            );
        }

        String status;

        if (completionPercentage >= 100) {
            completionPercentage = 100;
            status = "COMPLETED";
        } else if (completionPercentage > 0) {
            status = "IN_PROGRESS";
        } else {
            status = "NOT_STARTED";
        }

        Progress progress =
                progressDAO.findByStudentAndLesson(
                        studentId,
                        lessonId
                );

        if (progress == null) {

            progress = new Progress();

            progress.setStudentId(studentId);
            progress.setLessonId(lessonId);
            progress.setCompletionPercentage(
                    completionPercentage
            );
            progress.setStatus(status);

            progressDAO.save(progress);

        } else {

            progress.setCompletionPercentage(
                    completionPercentage
            );

            progress.setStatus(status);

            progressDAO.update(progress);
        }
    }

    private void validateIds(
            int studentId,
            int lessonId)
            throws ValidationException {

        if (studentId <= 0) {
            throw new ValidationException(
                    "Invalid student ID."
            );
        }

        if (lessonId <= 0) {
            throw new ValidationException(
                    "Invalid lesson ID."
            );
        }
    }
}
