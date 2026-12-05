<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Create Quiz</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>
            <h1>Create Quiz</h1>
            <p>Create a quiz for a lesson.</p>
        </div>

        <a
            href="<%= request.getContextPath() %>/teacher/dashboard"
            class="btn btn-secondary">
            Dashboard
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
            action="<%= request.getContextPath() %>/teacher/quiz/create">

            <div class="form-group">

                <label>Lesson ID</label>

                <input
                    type="number"
                    name="lessonId"
                    min="1"
                    value="<%= request.getAttribute("lessonId") != null
                            ? request.getAttribute("lessonId")
                            : "" %>"
                    <%= request.getAttribute("lessonId") != null ? "readonly" : "" %>
                    required>

                <small>
                    The lesson is selected automatically when creating a quiz from a lesson.
                </small>

            </div>

            <div class="form-group">

                <label>Quiz Title</label>

                <input
                    type="text"
                    name="title"
                    maxlength="150"
                    required>

            </div>

            <div class="form-group">

                <label>Description</label>

                <textarea
                    name="description"
                    rows="5"></textarea>

            </div>

            <div class="form-group">

                <label>Time Limit (minutes)</label>

                <input
                    type="number"
                    name="timeLimit"
                    min="1"
                    max="300"
                    value="10"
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
                    value="50"
                    required>

            </div>

            <div class="form-actions">

                <a
                    href="<%= request.getContextPath() %>/teacher/dashboard"
                    class="btn btn-secondary">
                    Cancel
                </a>

                <button
                    type="submit"
                    class="btn btn-primary">
                    Create Quiz
                </button>

            </div>

        </form>

    </div>

</div>

</body>
</html>
