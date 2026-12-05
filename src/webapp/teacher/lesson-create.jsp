<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.Course" %>

<%
    Course course = (Course) request.getAttribute("course");
    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Create Lesson</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <div class="page-header">
        <div>
            <h1>Create Lesson</h1>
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
              action="<%= request.getContextPath() %>/teacher/lesson/create">

            <input type="hidden"
                   name="courseId"
                   value="<%= course.getCourseId() %>">

            <div class="form-group">
                <label for="title">Lesson Title</label>
                <input type="text"
                       id="title"
                       name="title"
                       required
                       maxlength="150">
            </div>

            <div class="form-group">
                <label for="sequenceNo">Sequence Number</label>
                <input type="number"
                       id="sequenceNo"
                       name="sequenceNo"
                       min="1"
                       required>
            </div>

            <div class="form-group">
                <label for="description">Description</label>
                <textarea id="description"
                          name="description"
                          rows="4"></textarea>
            </div>

            <div class="form-group">
                <label for="content">Lesson Content</label>
                <textarea id="content"
                          name="content"
                          rows="10"></textarea>
            </div>

            <button type="submit" class="btn btn-primary">
                Create Lesson
            </button>

        </form>

    </div>

</div>

</body>
</html>
