<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.User" %>

<%
    User loggedInUser =
            (User) session.getAttribute("loggedInUser");

    if (loggedInUser == null) {
        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
        return;
    }

    String error =
            (String) request.getAttribute("error");

    String title =
            (String) request.getAttribute("title");

    String subject =
            (String) request.getAttribute("subject");

    String description =
            (String) request.getAttribute("description");

    String status =
            (String) request.getAttribute("status");

    if (title == null) title = "";
    if (subject == null) subject = "";
    if (description == null) description = "";
    if (status == null || status.isEmpty()) status = "DRAFT";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Create Course - AR Learning System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <header class="dashboard-header">
        <div>
            <h1>Create New Course</h1>
            <p>Create a course and start adding lessons and AR resources.</p>
        </div>

        <div class="form-actions">
            <a href="<%= request.getContextPath() %>/teacher/dashboard"
               class="btn btn-secondary">
                Back to Dashboard
            </a>
        </div>
    </header>

    <% if (error != null) { %>
        <div class="alert alert-error">
            <%= error %>
        </div>
    <% } %>

    <section class="card">

        <form method="post"
              action="<%= request.getContextPath() %>/teacher/course/create">

            <div class="form-group">
                <label for="title">
                    Course Title
                </label>

                <input
                    type="text"
                    id="title"
                    name="title"
                    maxlength="150"
                    value="<%= title %>"
                    placeholder="Example: Introduction to Biology"
                    required>
            </div>

            <div class="form-group">
                <label for="subject">
                    Subject
                </label>

                <input
                    type="text"
                    id="subject"
                    name="subject"
                    maxlength="100"
                    value="<%= subject %>"
                    placeholder="Example: Biology"
                    required>
            </div>

            <div class="form-group">
                <label for="description">
                    Description
                </label>

                <textarea
                    id="description"
                    name="description"
                    rows="6"
                    placeholder="Describe what students will learn..."><%= description %></textarea>
            </div>

            <div class="form-group">
                <label for="status">
                    Course Status
                </label>

                <select id="status" name="status">
                    <option value="DRAFT"
                        <%= "DRAFT".equals(status) ? "selected" : "" %>>
                        Draft
                    </option>

                    <option value="PUBLISHED"
                        <%= "PUBLISHED".equals(status) ? "selected" : "" %>>
                        Published
                    </option>

                    <option value="ARCHIVED"
                        <%= "ARCHIVED".equals(status) ? "selected" : "" %>>
                        Archived
                    </option>
                </select>
            </div>

            <div class="form-actions">
                <a href="<%= request.getContextPath() %>/teacher/dashboard"
                   class="btn btn-secondary">
                    Cancel
                </a>

                <button type="submit"
                        class="btn btn-primary">
                    Create Course
                </button>
            </div>

        </form>

    </section>

</div>

</body>
</html>
