<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.Question" %>
<%@ page import="com.areducation.model.Option" %>
<%@ page import="java.util.List" %>

<%
    Question question =
            (Question) request.getAttribute("question");

    List<Option> options =
            (List<Option>) request.getAttribute("options");

    Integer quizId =
            (Integer) request.getAttribute("quizId");

    int correctIndex = 0;

    if (options != null) {
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).isCorrect()) {
                correctIndex = i;
                break;
            }
        }
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Edit Question</title>

<link rel="stylesheet"
      href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>
            <h1>Edit Question</h1>
            <p>Update the question, options, marks and correct answer.</p>
        </div>

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="alert alert-error">
            <%= request.getAttribute("error") %>
        </div>

    <% } %>

    <div class="card">

        <form method="post"
              action="<%= request.getContextPath() %>/teacher/question/edit">

            <input type="hidden"
                   name="questionId"
                   value="<%= question.getQuestionId() %>">

            <input type="hidden"
                   name="quizId"
                   value="<%= quizId %>">

            <div class="form-group">

                <label>Question</label>

                <textarea
                    name="questionText"
                    rows="4"
                    maxlength="1000"
                    required><%= question.getQuestionText() %></textarea>

            </div>

            <div class="form-group">

                <label>Marks</label>

                <input
                    type="number"
                    name="marks"
                    min="1"
                    max="100"
                    value="<%= question.getMarks() %>"
                    required>

            </div>

            <% for (int i = 0; i < 4; i++) { %>

                <div class="form-group">

                    <label>Option <%= i + 1 %></label>

                    <input
                        type="text"
                        name="option<%= i + 1 %>"
                        maxlength="500"
                        value="<%= options != null && options.size() > i
                                ? options.get(i).getOptionText()
                                : "" %>"
                        required>

                </div>

            <% } %>

            <div class="form-group">

                <label>Correct Option</label>

                <select name="correctIndex" required>

                    <option value="0"
                        <%= correctIndex == 0 ? "selected" : "" %>>
                        Option 1
                    </option>

                    <option value="1"
                        <%= correctIndex == 1 ? "selected" : "" %>>
                        Option 2
                    </option>

                    <option value="2"
                        <%= correctIndex == 2 ? "selected" : "" %>>
                        Option 3
                    </option>

                    <option value="3"
                        <%= correctIndex == 3 ? "selected" : "" %>>
                        Option 4
                    </option>

                </select>

            </div>

            <div class="form-actions">

                <a
                    href="<%= request.getContextPath() %>/teacher/quiz?id=<%= quizId %>"
                    class="btn btn-secondary">
                    Cancel
                </a>

                <button
                    type="submit"
                    class="btn btn-primary">
                    Save Question
                </button>

            </div>

        </form>

    </div>

</div>

</body>
</html>
