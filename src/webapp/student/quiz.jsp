<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.Quiz" %>
<%@ page import="com.areducation.model.Question" %>
<%@ page import="com.areducation.model.Option" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>

<%
    Quiz quiz =
            (Quiz) request.getAttribute("quiz");

    List<Question> questions =
            (List<Question>) request.getAttribute("questions");

    Map<Integer, List<Option>>
            optionsByQuestion =
            (Map<Integer, List<Option>>)
                    request.getAttribute("optionsByQuestion");
%>

<!DOCTYPE html>

<html lang="en">

<head>

<meta charset="UTF-8">

<meta name="viewport"
      content="width=device-width, initial-scale=1.0">

<title><%= quiz.getTitle() %></title>

<link rel="stylesheet"
      href="<%= request.getContextPath() %>/css/style.css">

<style>

.quiz-timer {
    position: sticky;
    top: 10px;
    z-index: 100;
    padding: 15px;
    margin-bottom: 20px;
    text-align: center;
    font-size: 22px;
    font-weight: bold;
    background: #f5f7fa;
    border-radius: 10px;
}

.quiz-timer.warning {
    background: #fff3cd;
}

.quiz-timer.danger {
    background: #f8d7da;
}

.quiz-option {
    display: block;
    padding: 12px;
    margin: 8px 0;
    border: 1px solid #ddd;
    border-radius: 8px;
    cursor: pointer;
}

.quiz-option:hover {
    background: #f5f5f5;
}

.quiz-question {
    margin-bottom: 20px;
}

</style>

</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>

            <h1>
                <%= quiz.getTitle() %>
            </h1>

            <p>
                Complete all questions and submit your answers.
            </p>

        </div>

        <a
            href="<%= request.getContextPath() %>/student/lesson?id=<%= request.getAttribute("lessonId") != null ? request.getAttribute("lessonId") : "" %>"
            class="btn">
            Dashboard
        </a>

    </div>


    <div class="card">

        <h2>Quiz Instructions</h2>

        <% if (quiz.getDescription() != null
                && !quiz.getDescription().isEmpty()) { %>

            <p>
                <%= quiz.getDescription() %>
            </p>

        <% } %>

        <p>
            <strong>Time Limit:</strong>
            <%= quiz.getTimeLimit() %> minutes
        </p>

        <p>
            <strong>Passing Score:</strong>
            <%= quiz.getPassingScore() %>%
        </p>

    </div>


    <!-- TIMER -->

    <div id="quizTimer"
         class="quiz-timer">

        Time Remaining:
        <span id="timerDisplay">--:--</span>

    </div>


    <form
        id="quizForm"
        method="post"
        action="<%= request.getContextPath() %>/student/quiz">

        <input
            type="hidden"
            name="quizId"
            value="<%= quiz.getQuizId() %>">


        <%
            int questionNumber = 1;

            for (Question question : questions) {

                List<Option> options =
                        optionsByQuestion.get(
                                question.getQuestionId()
                        );
        %>

        <div class="card quiz-question">

            <h3>
                Question <%= questionNumber %>
            </h3>

            <p>

                <strong>
                    <%= question.getQuestionText() %>
                </strong>

                <span>
                    (<%= question.getMarks() %> marks)
                </span>

            </p>


            <% if (options != null) { %>

                <% for (Option option : options) { %>

                    <label class="quiz-option">

                        <input
                            type="radio"
                            name="question_<%= question.getQuestionId() %>"
                            value="<%= option.getOptionId() %>"
                            required>

                        <%= option.getOptionText() %>

                    </label>

                <% } %>

            <% } %>

        </div>

        <%
                questionNumber++;
            }
        %>


        <div class="form-actions">

            <button
                type="submit"
                class="btn btn-primary">

                Submit Quiz

            </button>

        </div>

    </form>

</div>


<script>

(function () {

    const timeLimitMinutes =
        <%= quiz.getTimeLimit() %>;

    let remainingSeconds =
        timeLimitMinutes * 60;

    const timerDisplay =
        document.getElementById("timerDisplay");

    const timerBox =
        document.getElementById("quizTimer");

    const quizForm =
        document.getElementById("quizForm");

    let submitted = false;

    function updateTimer() {

        const minutes =
            Math.floor(remainingSeconds / 60);

        const seconds =
            remainingSeconds % 60;

        timerDisplay.textContent =
            String(minutes).padStart(2, "0")
            + ":"
            + String(seconds).padStart(2, "0");

        if (remainingSeconds <= 60) {

            timerBox.classList.add("danger");

        } else if (remainingSeconds <= 180) {

            timerBox.classList.add("warning");

        }

        if (remainingSeconds <= 0) {

            if (!submitted) {

                submitted = true;

                alert(
                    "Time is up. Your quiz will be submitted."
                );

                quizForm.submit();
            }

            return;
        }

        remainingSeconds--;

    }

    quizForm.addEventListener(
        "submit",
        function () {
            submitted = true;
        }
    );

    updateTimer();

    setInterval(
        updateTimer,
        1000
    );

})();

</script>

</body>

</html>
