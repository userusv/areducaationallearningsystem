<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.areducation.model.Lesson" %>
<%@ page import="com.areducation.model.ARResource" %>
<%@ page import="com.areducation.model.Quiz" %>

<%
    Lesson lesson =
            (Lesson) request.getAttribute("lesson");

    List<ARResource> arResources =
            (List<ARResource>) request.getAttribute("arResources");

    List<Quiz> quizzes =
            (List<Quiz>) request.getAttribute("quizzes");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title><%= lesson.getTitle() %></title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

</head>

<body>

<header class="topbar">

    <strong>AR Learning System</strong>

    <a href="${pageContext.request.contextPath}/student/course?id=<%= request.getAttribute("courseId") != null ? request.getAttribute("courseId") : "" %>">
        Dashboard
    </a>

</header>

<main class="dashboard">

    <section class="lesson-content">

        <h1>
            <%= lesson.getTitle() %>
        </h1>

        <p>
            <%= lesson.getDescription() %>
        </p>

        <div class="lesson-text">

            <%= lesson.getContent() %>

        </div>

    </section>

    <section>

        <h2>AR Learning Resources</h2>

        <div class="course-grid">

            <%
                if (arResources == null || arResources.isEmpty()) {
            %>

                <div class="empty-state">
                    No AR resources available for this lesson.
                </div>

            <%
                } else {

                    for (ARResource resource : arResources) {
            %>

                <article class="course-card ar-card ar-resource-card">

                    <div class="ar-resource-icon">
                        AR
                    </div>

                    <h3>
                        <%= resource.getTitle() %>
                    </h3>

                    <p>
                        <%= resource.getDescription() %>
                    </p>

                    <p>
                        <strong>Type:</strong>
                        <%= resource.getResourceType() %>
                    </p>

                    <p>
                        <strong>Marker Code:</strong>
                        <%= resource.getMarkerCode() %>
                    </p>

                    <p>
                        <strong>Instructions:</strong>
                        <%= resource.getInstructions() %>
                    </p>

                    <%
                        if (resource.getResourceUrl() != null
                                && !resource.getResourceUrl().isBlank()) {
                    %>

                        <a class="button"
                           href="<%= request.getContextPath() %>/student/ar?id=<%= resource.getArId() %>">
                            Launch AR Resource
                        </a>

                    <%
                        }
                    %>

                </article>

            <%
                    }
                }
            %>

        </div>

    </section>

    <section>

        <h2>Lesson Quizzes</h2>

        <div class="course-grid">

            <%
                if (quizzes == null || quizzes.isEmpty()) {
            %>

                <div class="empty-state">
                    No quizzes available for this lesson.
                </div>

            <%
                } else {

                    for (Quiz quiz : quizzes) {
            %>

                <article class="course-card">

                    <h3>
                        <%= quiz.getTitle() %>
                    </h3>

                    <p>
                        <%= quiz.getDescription() %>
                    </p>

                    <p>
                        <strong>Time Limit:</strong>
                        <%= quiz.getTimeLimit() %> minutes
                    </p>

                    <p>
                        <strong>Passing Score:</strong>
                        <%= quiz.getPassingScore() %>%
                    </p>

                    <a class="button"
                       href="${pageContext.request.contextPath}/student/quiz?id=<%= quiz.getQuizId() %>">
                        Take Quiz
                    </a>

                </article>

            <%
                    }
                }
            %>

        </div>

    </section>

</main>

</body>
</html>
