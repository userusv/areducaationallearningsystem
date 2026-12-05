<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Lesson" %>
<%@ page import="com.areducation.model.ARResource" %>
<%@ page import="com.areducation.model.Quiz" %>
<%@ page import="java.util.List" %>

<%
    Course course = (Course) request.getAttribute("course");
    Lesson lesson = (Lesson) request.getAttribute("lesson");
    String error = (String) request.getAttribute("error");
    List<ARResource> arResources =
            (List<ARResource>) request.getAttribute("arResources");

    List<Quiz> quizzes =
            (List<Quiz>) request.getAttribute("quizzes");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Lesson</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <div class="page-header">
        <div>
            <h1>Edit Lesson</h1>
            <p><%= course.getTitle() %></p>
        </div>

        <a class="btn"
           href="<%= request.getContextPath() %>/teacher/course?id=<%= course.getCourseId() %>">
            Back to Course
        </a>
    </div>

    <% if (error != null) { %>
        <div class="error-message">
            <%= error %>
        </div>
    <% } %>

    <div class="card">

        <form method="post"
              action="<%= request.getContextPath() %>/teacher/lesson/edit">

            <input type="hidden"
                   name="id"
                   value="<%= lesson.getLessonId() %>">

            <div class="form-group">
                <label for="title">Lesson Title</label>

                <input type="text"
                       id="title"
                       name="title"
                       maxlength="150"
                       required
                       value="<%= lesson.getTitle() %>">
            </div>

            <div class="form-group">
                <label for="sequenceNo">Sequence Number</label>

                <input type="number"
                       id="sequenceNo"
                       name="sequenceNo"
                       min="1"
                       required
                       value="<%= lesson.getSequenceNo() %>">
            </div>

            <div class="form-group">
                <label for="description">Description</label>

                <textarea id="description"
                          name="description"
                          rows="4"><%= lesson.getDescription() == null
                                  ? "" : lesson.getDescription() %></textarea>
            </div>

            <div class="form-group">
                <label for="content">Lesson Content</label>

                <textarea id="content"
                          name="content"
                          rows="12"><%= lesson.getContent() == null
                                  ? "" : lesson.getContent() %></textarea>
            </div>

            <button type="submit" class="btn btn-primary">
                Save Changes
            </button>

        </form>

    </div>

    <div class="card">

        <div class="page-header">
            <div>
                <h2>AR Resources</h2>
                <p>Interactive resources attached to this lesson.</p>
            </div>

            <a class="btn btn-primary"
               href="<%= request.getContextPath() %>/teacher/ar/create?lessonId=<%= lesson.getLessonId() %>">
                + Add AR Resource
            </a>
        </div>

        <% if (arResources == null || arResources.isEmpty()) { %>

            <p>No AR resources have been added to this lesson yet.</p>

        <% } else { %>

            <% for (ARResource resource : arResources) { %>

                <div class="card ar-resource-card">

                    <div class="ar-resource-icon">
                        AR
                    </div>

                    <h3><%= resource.getTitle() %></h3>

                    <p>
                        <strong>Marker:</strong>
                        <%= resource.getMarkerCode() %>
                    </p>

                    <p>
                        <strong>Type:</strong>
                        <%= resource.getResourceType() %>
                    </p>

                    <p>
                        <strong>Status:</strong>

                        <span class="status-badge status-<%= resource.getStatus().toLowerCase() %>">
                            <%= resource.getStatus() %>
                        </span>
                    </p>

                    <% if (resource.getDescription() != null &&
                           !resource.getDescription().isBlank()) { %>

                        <p>
                            <strong>Description:</strong>
                            <%= resource.getDescription() %>
                        </p>

                    <% } %>

                    <% if (resource.getResourceUrl() != null &&
                           !resource.getResourceUrl().isBlank()) { %>

                        <p>
                            <strong>Resource URL:</strong>
                            <a href="<%= resource.getResourceUrl() %>"
                               target="_blank"
                               rel="noopener noreferrer">
                                Open Resource
                            </a>
                        </p>

                    <% } %>

                    <% if (resource.getInstructions() != null &&
                           !resource.getInstructions().isBlank()) { %>

                        <p>
                            <strong>Instructions:</strong>
                            <%= resource.getInstructions() %>
                        </p>

                    <% } %>

                </div>

            <% } %>

        <% } %>

    </div>

    <div class="card">

        <div class="page-header">

            <div>
                <h2>Quizzes</h2>
                <p>Quizzes attached to this lesson.</p>
            </div>

            <a class="btn btn-primary"
               href="<%= request.getContextPath() %>/teacher/quiz/create?lessonId=<%= lesson.getLessonId() %>">
                + Add Quiz
            </a>

        </div>

        <% if (quizzes == null || quizzes.isEmpty()) { %>

            <p>No quizzes have been added to this lesson yet.</p>

        <% } else { %>

            <% for (Quiz quiz : quizzes) { %>

                <div class="card">

                    <h3>
                        <%= quiz.getTitle() %>
                    </h3>

                    <% if (quiz.getDescription() != null &&
                           !quiz.getDescription().isBlank()) { %>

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

                    <a class="btn btn-primary"
                       href="<%= request.getContextPath() %>/teacher/quiz?id=<%= quiz.getQuizId() %>">
                        Manage Quiz
                    </a>

                </div>

            <% } %>

        <% } %>

    </div>

</div>

</body>
</html>
