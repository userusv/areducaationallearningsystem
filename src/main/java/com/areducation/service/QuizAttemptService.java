package com.areducation.service;

import com.areducation.dao.QuizAttemptDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;

import java.util.List;
import java.util.Map;

public class QuizAttemptService {

    private final QuizAttemptDAO quizAttemptDAO;

    public QuizAttemptService() {
        this.quizAttemptDAO = new QuizAttemptDAO();
    }

    public int saveAttempt(
            int quizId,
            int studentId,
            int score,
            double percentage)
            throws DatabaseException, ValidationException {

        if (quizId <= 0) {
            throw new ValidationException("Invalid quiz ID.");
        }

        if (studentId <= 0) {
            throw new ValidationException("Invalid student ID.");
        }

        if (score < 0) {
            throw new ValidationException("Score cannot be negative.");
        }

        if (percentage < 0 || percentage > 100) {
            throw new ValidationException(
                    "Percentage must be between 0 and 100.");
        }

        return quizAttemptDAO.save(
                quizId,
                studentId,
                score,
                percentage
        );
    }

    public List<QuizAttemptDAO.QuizAttemptRecord>
            getStudentAttempts(int studentId)
            throws DatabaseException, ValidationException {

        if (studentId <= 0) {
            throw new ValidationException("Invalid student ID.");
        }

        return quizAttemptDAO.findByStudent(studentId);
    }
}
