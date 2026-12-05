<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Add Question</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>
            <h1>Add Question</h1>
            <p>Create a multiple-choice question.</p>
        </div>

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="alert alert-error">
            <%= request.getAttribute("error") %>
        </div>

    <% } %>

    <div class="card">

        <form
            method="post"
            action="<%= request.getContextPath() %>/teacher/question/create">

            <input
                type="hidden"
                name="quizId"
                value="<%= request.getParameter("quizId") %>">

            <div class="form-group">

                <label>Question</label>

                <textarea
                    name="questionText"
                    rows="4"
                    maxlength="1000"
                    required></textarea>

            </div>

            <div class="form-group">

                <label>Marks</label>

                <input
                    type="number"
                    name="marks"
                    min="1"
                    max="100"
                    value="1"
                    required>

            </div>

            <div class="form-group">

                <label>Option 1</label>

                <input
                    type="text"
                    name="option1"
                    maxlength="500"
                    required>

            </div>

            <div class="form-group">

                <label>Option 2</label>

                <input
                    type="text"
                    name="option2"
                    maxlength="500"
                    required>

            </div>

            <div class="form-group">

                <label>Option 3</label>

                <input
                    type="text"
                    name="option3"
                    maxlength="500"
                    required>

            </div>

            <div class="form-group">

                <label>Option 4</label>

                <input
                    type="text"
                    name="option4"
                    maxlength="500"
                    required>

            </div>

            <div class="form-group">

                <label>Correct Option</label>

                <select name="correctIndex" required>

                    <option value="0">Option 1</option>
                    <option value="1">Option 2</option>
                    <option value="2">Option 3</option>
                    <option value="3">Option 4</option>

                </select>

            </div>

            <div class="form-actions">

                <a
                    href="<%= request.getContextPath() %>/teacher/quiz?id=<%= request.getParameter("quizId") %>"
                    class="btn btn-secondary">
                    Cancel
                </a>

                <button
                    type="submit"
                    class="btn btn-primary">
                    Add Question
                </button>

            </div>

        </form>

    </div>

</div>

</body>
</html>
