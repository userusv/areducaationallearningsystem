<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.Quiz" %>
<%@ page import="com.areducation.model.Question" %>
<%@ page import="com.areducation.model.Option" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>

<%
    Quiz quiz = (Quiz) request.getAttribute("quiz");

    List<Question> questions =
            (List<Question>) request.getAttribute("questions");

    Map<Integer, List<Option>> optionsByQuestion =
            (Map<Integer, List<Option>>) request.getAttribute("optionsByQuestion");
%>

<!DOCTYPE html>
<html lang="en">

<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Manage Quiz</title>

<link rel="stylesheet"
      href="<%= request.getContextPath() %>/css/style.css">

<style>

.quiz-header-actions {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
    align-items: center;
}

.quiz-info {
    margin-top: 20px;
}

.quiz-info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
    gap: 15px;
    margin-top: 15px;
}

.quiz-info-item {
    padding: 15px;
    border-radius: 8px;
    background: #f5f7fa;
}

.quiz-info-item strong {
    display: block;
    margin-bottom: 5px;
}

.question-card {
    margin-top: 20px;
    padding: 20px;
    border: 1px solid #ddd;
    border-radius: 10px;
}

.question-header {
    display: flex;
    justify-content: space-between;
    gap: 15px;
    align-items: flex-start;
    flex-wrap: wrap;
}

.question-actions {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
}

.options-list {
    margin-top: 15px;
}

.option-row {
    padding: 10px 12px;
    margin-bottom: 8px;
    border-radius: 6px;
    background: #f7f7f7;
}

.option-correct {
    border: 2px solid #28a745;
    background: #eaf8ee;
}

.correct-label {
    font-weight: bold;
    color: #218838;
    margin-left: 8px;
}

.btn-danger {
    background: #dc3545;
    color: white;
    border: none;
}

.btn-danger:hover {
    background: #b02a37;
}

.empty-message {
    padding: 20px;
    text-align: center;
    background: #f7f7f7;
    border-radius: 8px;
    margin-top: 20px;
}

</style>

</head>

<body>

<div class="dashboard-container">

    <!-- PAGE HEADER -->

    <div class="page-header">

        <div>

            <h1>
                <%= quiz != null ? quiz.getTitle() : "Manage Quiz" %>
            </h1>

            <p>
                Manage quiz details, questions, options and answers.
            </p>

        </div>

        <div class="quiz-header-actions">

            <a
                href="<%= request.getContextPath() %>/teacher/quiz/create?lessonId=<%= quiz.getLessonId() %>"
                class="btn btn-primary">
                + Add Another Quiz
            </a>

            <a
                href="<%= request.getContextPath() %>/teacher/dashboard"
                class="btn btn-secondary">
                Dashboard
            </a>

        </div>

    </div>


    <!-- QUIZ INFORMATION -->

    <div class="card quiz-info">

        <h2>Quiz Information</h2>

        <% if (quiz != null) { %>

            <p>
                <strong>Description:</strong>
                <%= quiz.getDescription() != null
                        ? quiz.getDescription()
                        : "No description provided." %>
            </p>

            <div class="quiz-info-grid">

                <div class="quiz-info-item">

                    <strong>Quiz ID</strong>

                    <%= quiz.getQuizId() %>

                </div>

                <div class="quiz-info-item">

                    <strong>Lesson ID</strong>

                    <%= quiz.getLessonId() %>

                </div>

                <div class="quiz-info-item">

                    <strong>Time Limit</strong>

                    <%= quiz.getTimeLimit() %> minutes

                </div>

                <div class="quiz-info-item">

                    <strong>Passing Score</strong>

                    <%= quiz.getPassingScore() %>%

                </div>

            </div>

            <div style="margin-top:20px; display:flex; gap:10px; flex-wrap:wrap;">

                <!-- EDIT QUIZ -->

                <a
                    href="<%= request.getContextPath() %>/teacher/quiz/edit?id=<%= quiz.getQuizId() %>"
                    class="btn btn-primary">
                    Edit Quiz
                </a>


                <!-- ADD QUESTION -->

                <a
                    href="<%= request.getContextPath() %>/teacher/question/create?quizId=<%= quiz.getQuizId() %>"
                    class="btn btn-primary">
                    + Add Question
                </a>


                <!-- DELETE QUIZ -->

                <form
                    method="post"
                    action="<%= request.getContextPath() %>/teacher/quiz/delete"
                    style="display:inline;"
                    onsubmit="return confirm('Delete this quiz and all its questions? This cannot be undone.');">

                    <input
                        type="hidden"
                        name="quizId"
                        value="<%= quiz.getQuizId() %>">

                    <button
                        type="submit"
                        class="btn btn-danger">
                        Delete Quiz
                    </button>

                </form>

            </div>

        <% } %>

    </div>


    <!-- QUESTIONS -->

    <div class="card" style="margin-top:20px;">

        <h2>Questions</h2>

        <% if (questions == null || questions.isEmpty()) { %>

            <div class="empty-message">

                <p>No questions have been added to this quiz yet.</p>

                <a
                    href="<%= request.getContextPath() %>/teacher/question/create?quizId=<%= quiz.getQuizId() %>"
                    class="btn btn-primary">
                    + Add First Question
                </a>

            </div>

        <% } else { %>

            <% for (Question question : questions) { %>

                <%
                    List<Option> options =
                            optionsByQuestion != null
                            ? optionsByQuestion.get(question.getQuestionId())
                            : null;
                %>

                <div class="question-card">

                    <div class="question-header">

                        <div>

                            <h3>
                                Question <%= question.getQuestionId() %>
                            </h3>

                            <p>
                                <strong>
                                    <%= question.getQuestionText() %>
                                </strong>
                            </p>

                            <p>
                                Marks:
                                <strong>
                                    <%= question.getMarks() %>
                                </strong>
                            </p>

                        </div>


                        <!-- QUESTION ACTIONS -->

                        <div class="question-actions">

                            <!-- EDIT QUESTION -->

                            <a
                                href="<%= request.getContextPath() %>/teacher/question/edit?questionId=<%= question.getQuestionId() %>&quizId=<%= quiz.getQuizId() %>"
                                class="btn btn-secondary">
                                Edit Question
                            </a>


                            <!-- DELETE QUESTION -->

                            <form
                                method="post"
                                action="<%= request.getContextPath() %>/teacher/question/delete"
                                style="display:inline;"
                                onsubmit="return confirm('Delete this question?');">

                                <input
                                    type="hidden"
                                    name="questionId"
                                    value="<%= question.getQuestionId() %>">

                                <input
                                    type="hidden"
                                    name="quizId"
                                    value="<%= quiz.getQuizId() %>">

                                <button
                                    type="submit"
                                    class="btn btn-danger">
                                    Delete Question
                                </button>

                            </form>

                        </div>

                    </div>


                    <!-- OPTIONS -->

                    <div class="options-list">

                        <h4>Options</h4>

                        <% if (options != null && !options.isEmpty()) { %>

                            <% for (int i = 0; i < options.size(); i++) { %>

                                <%
                                    Option option = options.get(i);
                                %>

                                <div class="option-row <%= option.isCorrect()
                                        ? "option-correct"
                                        : "" %>">

                                    <strong>
                                        Option <%= i + 1 %>:
                                    </strong>

                                    <%= option.getOptionText() %>

                                    <% if (option.isCorrect()) { %>

                                        <span class="correct-label">
                                            ✓ Correct Answer
                                        </span>

                                    <% } %>

                                </div>

                            <% } %>

                        <% } else { %>

                            <p>No options found for this question.</p>

                        <% } %>

                    </div>

                </div>

            <% } %>

        <% } %>

    </div>

</div>

</body>

</html>
