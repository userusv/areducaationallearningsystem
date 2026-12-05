package com.areducation.service;

import com.areducation.dao.OptionDAO;
import com.areducation.dao.QuestionDAO;
import com.areducation.dao.QuizDAO;
import com.areducation.exception.DatabaseException;
import com.areducation.exception.ValidationException;
import com.areducation.model.Option;
import com.areducation.model.Question;
import com.areducation.model.Quiz;

import java.util.List;

public class TeacherQuizService {

    private final QuizDAO quizDAO;
    private final QuestionDAO questionDAO;
    private final OptionDAO optionDAO;
    private final LessonService lessonService;
    private final CourseService courseService;

    public TeacherQuizService() {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        this.lessonService = new LessonService();
        this.courseService = new CourseService();
    }

    /*
     * ---------------------------------------------------------
     * QUIZ OWNERSHIP
     * ---------------------------------------------------------
     */

    public boolean verifyLessonOwnership(
            int lessonId,
            int teacherId)
            throws DatabaseException, ValidationException {

        if (lessonId <= 0 || teacherId <= 0) {
            throw new ValidationException(
                    "Invalid lesson or teacher ID."
            );
        }

        var lesson = lessonService.getLesson(lessonId);

        if (lesson == null) {
            return false;
        }

        var course =
                courseService.getCourse(
                        lesson.getCourseId()
                );

        if (course == null) {
            return false;
        }

        return course.getTeacherId() == teacherId;
    }

    public Quiz getOwnedQuiz(
            int quizId,
            int teacherId)
            throws DatabaseException, ValidationException {

        if (quizId <= 0 || teacherId <= 0) {
            throw new ValidationException(
                    "Invalid quiz or teacher ID."
            );
        }

        Quiz quiz = quizDAO.findById(quizId);

        if (quiz == null) {
            return null;
        }

        var lesson =
                lessonService.getLesson(
                        quiz.getLessonId()
                );

        if (lesson == null) {
            return null;
        }

        var course =
                courseService.getCourse(
                        lesson.getCourseId()
                );

        if (course == null) {
            return null;
        }

        if (course.getTeacherId() != teacherId) {
            return null;
        }

        return quiz;
    }

    /*
     * ---------------------------------------------------------
     * QUIZ CRUD
     * ---------------------------------------------------------
     */

    public int createQuiz(
            int lessonId,
            int teacherId,
            String title,
            String description,
            int timeLimit,
            double passingScore)
            throws DatabaseException, ValidationException {

        if (!verifyLessonOwnership(
                lessonId,
                teacherId)) {

            throw new ValidationException(
                    "You do not own this lesson."
            );
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException(
                    "Quiz title is required."
            );
        }

        if (timeLimit < 0) {
            throw new ValidationException(
                    "Time limit cannot be negative."
            );
        }

        if (passingScore < 0 || passingScore > 100) {
            throw new ValidationException(
                    "Passing score must be between 0 and 100."
            );
        }

        Quiz quiz = new Quiz();

        quiz.setLessonId(lessonId);
        quiz.setTitle(title.trim());
        quiz.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );
        quiz.setTimeLimit(timeLimit);
        quiz.setPassingScore(passingScore);

        return quizDAO.create(quiz);
    }

    public void updateQuiz(
            int quizId,
            int teacherId,
            String title,
            String description,
            int timeLimit,
            double passingScore)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException(
                    "Quiz title is required."
            );
        }

        if (timeLimit < 0) {
            throw new ValidationException(
                    "Time limit cannot be negative."
            );
        }

        if (passingScore < 0 || passingScore > 100) {
            throw new ValidationException(
                    "Passing score must be between 0 and 100."
            );
        }

        quiz.setTitle(title.trim());

        quiz.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );

        quiz.setTimeLimit(timeLimit);
        quiz.setPassingScore(passingScore);

        if (!quizDAO.update(quiz)) {
            throw new DatabaseException(
                    "Quiz could not be updated."
            );
        }
    }

    public void deleteQuiz(
            int quizId,
            int teacherId)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        List<Question> questions =
                questionDAO.findByQuiz(quizId);

        for (Question question : questions) {

            List<Option> options =
                    optionDAO.findByQuestion(
                            question.getQuestionId()
                    );

            for (Option option : options) {
                optionDAO.delete(
                        option.getOptionId()
                );
            }

            questionDAO.delete(
                    question.getQuestionId()
            );
        }

        if (!quizDAO.delete(quizId)) {
            throw new DatabaseException(
                    "Quiz could not be deleted."
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * QUESTIONS
     * ---------------------------------------------------------
     */

    public int createQuestion(
            int quizId,
            int teacherId,
            String questionText,
            int marks,
            String[] options,
            int correctIndex)
            throws DatabaseException, ValidationException {

        if (options == null || options.length != 4) {
            throw new ValidationException(
                    "Each question must contain exactly four options."
            );
        }

        return createQuestion(
                quizId,
                teacherId,
                questionText,
                marks,
                options[0],
                options[1],
                options[2],
                options[3],
                correctIndex
        );
    }

    public int createQuestion(
            int quizId,
            int teacherId,
            String questionText,
            int marks,
            String option1,
            String option2,
            String option3,
            String option4,
            int correctIndex)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        validateQuestionData(
                questionText,
                marks,
                option1,
                option2,
                option3,
                option4,
                correctIndex
        );

        Question question = new Question();

        question.setQuizId(quizId);
        question.setQuestionText(
                questionText.trim()
        );
        question.setMarks(marks);

        int questionId =
                questionDAO.create(question);

        String[] optionTexts = {
            option1,
            option2,
            option3,
            option4
        };

        for (int i = 0; i < 4; i++) {

            Option option = new Option();

            option.setQuestionId(questionId);

            option.setOptionText(
                    optionTexts[i].trim()
            );

            option.setCorrect(
                    i == correctIndex
            );

            optionDAO.create(option);
        }

        return questionId;
    }

    public List<Question> getQuestions(
            int quizId,
            int teacherId)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        return questionDAO.findByQuiz(quizId);
    }

    public List<Option> getOptions(
            int questionId,
            int teacherId)
            throws DatabaseException, ValidationException {

        if (questionId <= 0) {
            throw new ValidationException(
                    "Invalid question ID."
            );
        }

        Question question =
                questionDAO.findById(questionId);

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        Quiz quiz =
                getOwnedQuiz(
                        question.getQuizId(),
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "You do not own this question."
            );
        }

        return optionDAO.findByQuestion(questionId);
    }

    /*
     * ---------------------------------------------------------
     * UPDATE QUESTION
     *
     * IMPORTANT:
     * Existing option IDs are preserved.
     *
     * Option order is determined by OptionDAO:
     *
     * ORDER BY option_id
     *
     * Therefore:
     *
     * index 0 = option 1
     * index 1 = option 2
     * index 2 = option 3
     * index 3 = option 4
     *
     * Exactly ONE option is marked correct.
     * ---------------------------------------------------------
     */

    public void updateQuestion(
            int questionId,
            int quizId,
            int teacherId,
            String questionText,
            int marks,
            String option1,
            String option2,
            String option3,
            String option4,
            int correctIndex)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        Question question =
                questionDAO.findById(
                        questionId
                );

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        if (question.getQuizId() != quizId) {
            throw new ValidationException(
                    "Question does not belong to this quiz."
            );
        }

        validateQuestionData(
                questionText,
                marks,
                option1,
                option2,
                option3,
                option4,
                correctIndex
        );

        List<Option> options =
                optionDAO.findByQuestion(
                        questionId
                );

        if (options.size() != 4) {
            throw new ValidationException(
                    "Each question must contain exactly four options."
            );
        }

        /*
         * Update the question itself.
         */

        question.setQuestionText(
                questionText.trim()
        );

        question.setMarks(marks);

        if (!questionDAO.update(question)) {
            throw new DatabaseException(
                    "Question could not be updated."
            );
        }

        String[] optionTexts = {
            option1,
            option2,
            option3,
            option4
        };

        /*
         * Update existing option IDs.
         *
         * This is the critical fix.
         *
         * We do NOT delete and recreate options.
         * We do NOT rely on a random database order.
         * We update each existing option explicitly.
         */

        for (int i = 0; i < 4; i++) {

            Option option =
                    options.get(i);

            option.setOptionText(
                    optionTexts[i].trim()
            );

            /*
             * Exactly one correct answer.
             */
            option.setCorrect(
                    i == correctIndex
            );

            if (!optionDAO.update(option)) {
                throw new DatabaseException(
                        "Option could not be updated."
                );
            }
        }

        /*
         * Final database verification.
         */

        List<Option> finalOptions =
                optionDAO.findByQuestion(
                        questionId
                );

        int correctCount = 0;

        for (Option option : finalOptions) {

            if (option.isCorrect()) {
                correctCount++;
            }
        }

        if (correctCount != 1) {
            throw new DatabaseException(
                    "Question must have exactly one correct option."
            );
        }
    }

    public void deleteQuestion(
            int questionId,
            int quizId)
            throws DatabaseException, ValidationException {

        Question question =
                questionDAO.findById(questionId);

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        if (question.getQuizId() != quizId) {
            throw new ValidationException(
                    "Question does not belong to this quiz."
            );
        }

        List<Option> options =
                optionDAO.findByQuestion(questionId);

        for (Option option : options) {
            optionDAO.delete(option.getOptionId());
        }

        if (!questionDAO.delete(questionId)) {
            throw new DatabaseException(
                    "Question could not be deleted."
            );
        }
    }

    public void deleteQuestion(
            int questionId,
            int quizId,
            int teacherId)
            throws DatabaseException, ValidationException {

        Quiz quiz =
                getOwnedQuiz(
                        quizId,
                        teacherId
                );

        if (quiz == null) {
            throw new ValidationException(
                    "Quiz not found or you do not own it."
            );
        }

        Question question =
                questionDAO.findById(
                        questionId
                );

        if (question == null) {
            throw new ValidationException(
                    "Question not found."
            );
        }

        if (question.getQuizId() != quizId) {
            throw new ValidationException(
                    "Question does not belong to this quiz."
            );
        }

        List<Option> options =
                optionDAO.findByQuestion(
                        questionId
                );

        for (Option option : options) {

            optionDAO.delete(
                    option.getOptionId()
            );
        }

        if (!questionDAO.delete(questionId)) {
            throw new DatabaseException(
                    "Question could not be deleted."
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * VALIDATION
     * ---------------------------------------------------------
     */

    private void validateQuestionData(
            String questionText,
            int marks,
            String option1,
            String option2,
            String option3,
            String option4,
            int correctIndex)
            throws ValidationException {

        if (questionText == null
                || questionText.trim().isEmpty()) {

            throw new ValidationException(
                    "Question text is required."
            );
        }

        if (marks < 1 || marks > 100) {

            throw new ValidationException(
                    "Marks must be between 1 and 100."
            );
        }

        if (correctIndex < 0
                || correctIndex > 3) {

            throw new ValidationException(
                    "Select exactly one correct answer."
            );
        }

        String[] options = {
            option1,
            option2,
            option3,
            option4
        };

        for (String option : options) {

            if (option == null
                    || option.trim().isEmpty()) {

                throw new ValidationException(
                        "All four options are required."
                );
            }

            if (option.trim().length() > 500) {

                throw new ValidationException(
                        "Each option must be 500 characters or less."
                );
            }
        }
    }
}
