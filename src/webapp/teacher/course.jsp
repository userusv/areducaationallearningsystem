<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Lesson" %>
<%@ page import="java.util.List" %>

<%
    Course course = (Course) request.getAttribute("course");
    List<Lesson> lessons =
            (List<Lesson>) request.getAttribute("lessons");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Manage Course</title>
    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="dashboard-container">

    <div class="page-header">
        <div>
            <h1>Manage Course</h1>
            <p><%= course.getTitle() %></p>
        </div>

        <div class="form-actions">

            <a href="<%= request.getContextPath() %>/teacher/course/edit?id=<%= course.getCourseId() %>"
               class="btn btn-primary">
                Edit Course
            </a>

            <% if (!"ARCHIVED".equals(course.getStatus())) { %>

                <form method="post"
                      action="<%= request.getContextPath() %>/teacher/course/archive"
                      style="display:inline;"
                      onsubmit="return confirm('Archive this course? The course and its content will be preserved, but it will no longer be active.');">

                    <input type="hidden"
                           name="courseId"
                           value="<%= course.getCourseId() %>">

                    <button type="submit"
                            class="btn btn-secondary">
                        Archive Course
                    </button>

                </form>

            <% } %>

            <a href="<%= request.getContextPath() %>/teacher/dashboard"
               class="btn btn-secondary">
                Back to Dashboard
            </a>

        </div>
    </div>

    <div class="card">

        <h2>Course Information</h2>

        <p>
            <strong>Title:</strong>
            <%= course.getTitle() %>
        </p>

        <p>
            <strong>Subject:</strong>
            <%= course.getSubject() %>
        </p>

        <p>
            <strong>Status:</strong>
            <%= course.getStatus() %>
        </p>

        <p>
            <strong>Description:</strong>
            <%= course.getDescription() %>
        </p>

    </div>

    <div class="card">

        <div class="page-header">
            <h2>Lessons</h2>

            <a class="btn"
               href="<%= request.getContextPath() %>/teacher/lesson/create?courseId=<%= course.getCourseId() %>">
                Add Lesson
            </a>
        </div>

        <% if (lessons == null || lessons.isEmpty()) { %>

            <p>No lessons have been added to this course yet.</p>

        <% } else { %>

            <div class="course-list">

                <% for (Lesson lesson : lessons) { %>

                    <div class="course-card">

                        <div class="course-cover-wrap">
                            <img
                                class="course-cover"
                                src="https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=900&q=80"
                                alt="Lesson"
                                onerror="this.src='https://placehold.co/900x500/06b6d4/ffffff?text=Lesson';">
                        </div>

                        <div class="course-card-content">

                        <h3>
                            <%= lesson.getSequenceNo() %>.
                            <%= lesson.getTitle() %>
                        </h3>

                        <p>
                            <%= lesson.getDescription() %>
                        </p>

                        <p>
                            <strong>Lesson ID:</strong>
                            <%= lesson.getLessonId() %>
                        </p>

                        <a class="btn"
                           href="<%= request.getContextPath() %>/teacher/lesson/edit?id=<%= lesson.getLessonId() %>">
                            Manage Lesson
                        </a>

                        </div>

                    </div>

                <% } %>

            </div>

        <% } %>

    </div>

</div>

</body>
</html>
