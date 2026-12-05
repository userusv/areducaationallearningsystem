<%@ page contentType="text/html;charset=UTF-8" %>
<%
    Object resultCourseId =
            request.getAttribute("courseId");

    Object resultLessonId =
            request.getAttribute("lessonId");

    String courseId =
            resultCourseId != null
                    ? resultCourseId.toString()
                    : null;

    String lessonId =
            resultLessonId != null
                    ? resultLessonId.toString()
                    : null;
%>

<%@ page import="com.areducation.model.Quiz" %>

<%
    Quiz quiz = (Quiz) request.getAttribute("quiz");

    int score = (Integer) request.getAttribute("score");

    double percentage =
            (Double) request.getAttribute("percentage");

    boolean passed =
            (Boolean) request.getAttribute("passed");

    int attemptId =
            (Integer) request.getAttribute("attemptId");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Quiz Result</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

</head>

<body>

<header class="topbar">

    <strong>AR Learning System</strong>

    <a href="${pageContext.request.contextPath}/student/course?id=<%= courseId != null ? courseId : "" %>">
        Course Workspace
    </a>

</header>

<main class="dashboard">

    <section class="result-card">

        <h1>Quiz Result</h1>

        <h2>
            <%= quiz.getTitle() %>
        </h2>

        <div class="result-score">

            <p>
                <strong>Score:</strong>
                <%= score %>
            </p>

            <p>
                <strong>Percentage:</strong>
                <%= String.format("%.2f", percentage) %>%
            </p>

            <p>
                <strong>Passing Score:</strong>
                <%= quiz.getPassingScore() %>%
            </p>

            <p>
                <strong>Attempt ID:</strong>
                <%= attemptId %>
            </p>

        </div>

        <%
            if (passed) {
        %>

            <div class="success-message">
                Congratulations! You passed the quiz.
            </div>

        <%
            } else {
        %>

            <div class="error-message">
                You did not pass this attempt.
                Review the lesson and try again.
            </div>

        <%
            }
        %>

        <br>

        <a class="button"
           href="${pageContext.request.contextPath}/student/course?id=<%= courseId != null ? courseId : "" %>">
            ← Back to Course
        </a>

    </section>

</main>

</body>
</html>
