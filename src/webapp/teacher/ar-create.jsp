<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Lesson" %>

<%
    Course course =
            (Course) request.getAttribute("course");

    Lesson lesson =
            (Lesson) request.getAttribute("lesson");

    String error =
            (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Add AR Resource</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <div class="page-header">

        <div>
            <h1>Add AR Resource</h1>

            <p>
                <%= course.getTitle() %>
                →
                <%= lesson.getTitle() %>
            </p>
        </div>

        <a class="btn"
           href="<%= request.getContextPath() %>/teacher/lesson/edit?id=<%= lesson.getLessonId() %>">
            Back to Lesson
        </a>

    </div>

    <% if (error != null) { %>

        <div class="error-message">
            <%= error %>
        </div>

    <% } %>

    <div class="card">

        <form method="post"
              action="<%= request.getContextPath() %>/teacher/ar/create">

            <input type="hidden"
                   name="lessonId"
                   value="<%= lesson.getLessonId() %>">

            <div class="form-group">

                <label for="title">
                    AR Resource Title
                </label>

                <input type="text"
                       id="title"
                       name="title"
                       maxlength="150"
                       required>

            </div>

            <div class="form-group">

                <label for="description">
                    Description
                </label>

                <textarea id="description"
                          name="description"
                          rows="4"></textarea>

            </div>

            <div class="form-group">

                <label for="markerCode">
                    Marker Code
                </label>

                <input type="text"
                       id="markerCode"
                       name="markerCode"
                       maxlength="100"
                       placeholder="Example: HEART_AR_002"
                       required>

            </div>

            <div class="form-group">

                <label for="resourceType">
                    Resource Type
                </label>

                <select id="resourceType"
                        name="resourceType"
                        required>

                    <option value="MODEL_3D">
                        3D Model
                    </option>

                    <option value="WEB_AR">
                        Web AR
                    </option>

                    <option value="IMAGE">
                        Image
                    </option>

                    <option value="VIDEO">
                        Video
                    </option>

                </select>

            </div>

            <div class="form-group">

                <label for="resourceUrl">
                    Resource URL
                </label>

                <input type="text"
                       id="resourceUrl"
                       name="resourceUrl"
                       maxlength="500"
                       placeholder="/resources/ar/example.glb">

            </div>

            <div class="form-group">

                <label for="instructions">
                    AR Instructions
                </label>

                <textarea id="instructions"
                          name="instructions"
                          rows="6"
                          placeholder="Point the camera at the marker and follow the instructions..."></textarea>

            </div>

            <div class="form-group">

                <label for="status">
                    Status
                </label>

                <select id="status"
                        name="status">

                    <option value="DRAFT">
                        Draft
                    </option>

                    <option value="PUBLISHED">
                        Published
                    </option>

                </select>

            </div>

            <button type="submit"
                    class="btn btn-primary">
                Create AR Resource
            </button>

        </form>

    </div>

</div>

</body>
</html>
