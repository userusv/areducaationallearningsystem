package com.areducation.service;

import com.areducation.dao.LessonDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Lesson;

import java.util.List;

public class LessonService {

    private final LessonDAO lessonDAO;

    public LessonService() {
        lessonDAO = new LessonDAO();
    }

    public Lesson getLesson(int lessonId)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0) {
            throw new ValidationException(
                    "Invalid lesson ID."
            );
        }

        return lessonDAO.findById(lessonId);
    }

    public List<Lesson> getLessonsByCourse(int courseId)
            throws DatabaseException, ValidationException {

        if (courseId <= 0) {
            throw new ValidationException(
                    "Invalid course ID."
            );
        }

        return lessonDAO.findByCourse(courseId);
    }

    public int createLesson(
            int courseId,
            String title,
            String description,
            String content,
            int sequenceNo)
            throws DatabaseException, ValidationException {

        if (courseId <= 0) {
            throw new ValidationException(
                    "Invalid course ID."
            );
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException(
                    "Lesson title is required."
            );
        }

        if (sequenceNo <= 0) {
            throw new ValidationException(
                    "Sequence number must be greater than zero."
            );
        }

        Lesson lesson = new Lesson();

        lesson.setCourseId(courseId);
        lesson.setTitle(title.trim());
        lesson.setDescription(
                description == null ? "" : description.trim()
        );
        lesson.setContent(
                content == null ? "" : content.trim()
        );
        lesson.setSequenceNo(sequenceNo);

        return lessonDAO.save(lesson);
    }
    public void updateLesson(
            int lessonId,
            String title,
            String description,
            String content,
            int sequenceNo)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0) {
            throw new ValidationException(
                    "Invalid lesson ID."
            );
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException(
                    "Lesson title is required."
            );
        }

        if (sequenceNo <= 0) {
            throw new ValidationException(
                    "Sequence number must be greater than zero."
            );
        }

        Lesson lesson = lessonDAO.findById(lessonId);

        if (lesson == null) {
            throw new ValidationException(
                    "Lesson not found."
            );
        }

        lesson.setTitle(title.trim());
        lesson.setDescription(
                description == null ? "" : description.trim()
        );
        lesson.setContent(
                content == null ? "" : content.trim()
        );
        lesson.setSequenceNo(sequenceNo);

        lessonDAO.update(lesson);
    }

}
