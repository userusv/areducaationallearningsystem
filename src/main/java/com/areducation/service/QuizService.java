package com.areducation.service;

import com.areducation.dao.OptionDAO;
import com.areducation.dao.QuestionDAO;
import com.areducation.dao.QuizDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Option;
import com.areducation.model.Question;
import com.areducation.model.Quiz;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizService {

    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final OptionDAO optionDAO;

    public QuizService() {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
    }

    public Quiz getQuiz(int quizId)
            throws DatabaseException, ValidationException {

        if (quizId <= 0) {
            throw new ValidationException("Invalid quiz ID.");
        }

        return quizDAO.findById(quizId);
    }

    public List<Quiz> getQuizzesByLesson(int lessonId)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0) {
            throw new ValidationException("Invalid lesson ID.");
        }

        return quizDAO.findByLesson(lessonId);
    }

    public List<Question> getQuestions(int quizId)
            throws DatabaseException, ValidationException {

        if (quizId <= 0) {
            throw new ValidationException("Invalid quiz ID.");
        }

        return questionDAO.findByQuiz(quizId);
    }

    public List<Option> getOptions(int questionId)
            throws DatabaseException, ValidationException {

        if (questionId <= 0) {
            throw new ValidationException("Invalid question ID.");
        }

        return optionDAO.findByQuestion(questionId);
    }

    public Map<Integer, List<Option>> getQuizOptions(int quizId)
            throws DatabaseException, ValidationException {

        List<Question> questions = getQuestions(quizId);

        Map<Integer, List<Option>> optionsByQuestion = new HashMap<>();

        for (Question question : questions) {
            List<Option> options =
                    optionDAO.findByQuestion(question.getQuestionId());

            optionsByQuestion.put(
                    question.getQuestionId(),
                    options
            );
        }

        return optionsByQuestion;
    }

    public int calculateScore(
            List<Question> questions,
            Map<Integer, Integer> studentAnswers,
            Map<Integer, List<Option>> optionsByQuestion) {

        if (questions == null || studentAnswers == null
                || optionsByQuestion == null) {
            return 0;
        }

        int score = 0;

        for (Question question : questions) {

            Integer selectedOptionId =
                    studentAnswers.get(question.getQuestionId());

            if (selectedOptionId == null) {
                continue;
            }

            List<Option> options =
                    optionsByQuestion.get(question.getQuestionId());

            if (options == null) {
                continue;
            }

            for (Option option : options) {

                if (option.getOptionId() == selectedOptionId
                        && option.isCorrect()) {

                    score += question.getMarks();
                    break;
                }
            }
        }

        return score;
    }

    public double calculatePercentage(
            int score,
            List<Question> questions) {

        if (questions == null || questions.isEmpty()) {
            return 0.0;
        }

        int totalMarks = 0;

        for (Question question : questions) {
            totalMarks += question.getMarks();
        }

        if (totalMarks == 0) {
            return 0.0;
        }

        return (score * 100.0) / totalMarks;
    }

    public boolean isPassed(
            double percentage,
            Quiz quiz) {

        if (quiz == null) {
            return false;
        }

        return percentage >= quiz.getPassingScore();
    }
}
