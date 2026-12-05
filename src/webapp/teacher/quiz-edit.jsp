<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.Quiz" %>

<%
    Quiz quiz = (Quiz) request.getAttribute("quiz");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Edit Quiz</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>
            <h1>Edit Quiz</h1>
            <p>Update quiz information.</p>
        </div>

        <a
            href="<%= request.getContextPath() %>/teacher/quiz?id=<%= quiz.getQuizId() %>"
            class="btn btn-secondary">
            Back to Quiz
        </a>

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="alert alert-error">
            <%= request.getAttribute("error") %>
        </div>

    <% } %>

    <div class="card">

        <form
            method="post"
            action="<%= request.getContextPath() %>/teacher/quiz/edit">

            <input
                type="hidden"
                name="quizId"
                value="<%= quiz.getQuizId() %>">

            <div class="form-group">

                <label>Quiz Title</label>

                <input
                    type="text"
                    name="title"
                    maxlength="150"
                    value="<%= quiz.getTitle() %>"
                    required>

            </div>

            <div class="form-group">

                <label>Description</label>

                <textarea
                    name="description"
                    rows="5"><%= quiz.getDescription() == null ? "" : quiz.getDescription() %></textarea>

            </div>

            <div class="form-group">

                <label>Time Limit (minutes)</label>

                <input
                    type="number"
                    name="timeLimit"
                    min="1"
                    max="300"
                    value="<%= quiz.getTimeLimit() %>"
                    required>

            </div>

            <div class="form-group">

                <label>Passing Score (%)</label>

                <input
                    type="number"
                    name="passingScore"
                    min="0"
                    max="100"
                    step="0.01"
                    value="<%= quiz.getPassingScore() %>"
                    required>

            </div>

            <div class="form-actions">

                <a
                    href="<%= request.getContextPath() %>/teacher/quiz?id=<%= quiz.getQuizId() %>"
                    class="btn btn-secondary">
                    Cancel
                </a>

                <button
                    type="submit"
                    class="btn btn-primary">
                    Save Changes
                </button>

            </div>

        </form>

    </div>

</div>

</body>
</html>
