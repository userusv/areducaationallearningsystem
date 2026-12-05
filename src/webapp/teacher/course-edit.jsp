<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.User" %>
<%@ page import="jakarta.servlet.http.HttpServletResponse" %>

<%
    User loggedInUser =
            (User) session.getAttribute("loggedInUser");

    if (loggedInUser == null) {
        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
        return;
    }

    Course course =
            (Course) request.getAttribute("course");

    if (course == null) {
        response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "Course not found."
        );
        return;
    }

    String error =
            (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html lang="en">
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Edit Course - AR Learning System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

</head>

<body>

<div class="dashboard-container">

    <header class="dashboard-header">

        <div>
            <h1>Edit Course</h1>

            <p>
                Update the course information and publication status.
            </p>
        </div>

        <div class="form-actions">

            <a
                href="<%= request.getContextPath() %>/teacher/course?id=<%= course.getCourseId() %>"
                class="btn btn-secondary">
                Back to Course
            </a>

        </div>

    </header>

    <% if (error != null) { %>

        <div class="alert alert-error">
            <%= error %>
        </div>

    <% } %>

    <section class="card">

        <form
            method="post"
            action="<%= request.getContextPath() %>/teacher/course/edit">

            <input
                type="hidden"
                name="courseId"
                value="<%= course.getCourseId() %>">

            <div class="form-group">

                <label for="title">
                    Course Title
                </label>

                <input
                    type="text"
                    id="title"
                    name="title"
                    maxlength="150"
                    value="<%= course.getTitle() %>"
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
                    value="<%= course.getSubject() %>"
                    required>

            </div>

            <div class="form-group">

                <label for="description">
                    Description
                </label>

                <textarea
                    id="description"
                    name="description"
                    rows="7"><%= course.getDescription() == null
                            ? ""
                            : course.getDescription() %></textarea>

            </div>

            <div class="form-group">

                <label for="status">
                    Course Status
                </label>

                <select
                    id="status"
                    name="status">

                    <option
                        value="DRAFT"
                        <%= "DRAFT".equals(course.getStatus())
                                ? "selected"
                                : "" %>>
                        Draft
                    </option>

                    <option
                        value="PUBLISHED"
                        <%= "PUBLISHED".equals(course.getStatus())
                                ? "selected"
                                : "" %>>
                        Published
                    </option>

                    <option
                        value="ARCHIVED"
                        <%= "ARCHIVED".equals(course.getStatus())
                                ? "selected"
                                : "" %>>
                        Archived
                    </option>

                </select>

            </div>

            <div class="form-actions">

                <a
                    href="<%= request.getContextPath() %>/teacher/course?id=<%= course.getCourseId() %>"
                    class="btn btn-secondary">
                    Cancel
                </a>

                <button
                    type="submit"
                    class="btn btn-primary">
                    Save Changes
                </button>

            </div>

        </form>

    </section>

</div>

</body>
</html>
