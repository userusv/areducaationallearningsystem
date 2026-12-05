<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.User" %>

<%
    User user = (User) request.getAttribute("user");
    List<Course> courses =
            (List<Course>) request.getAttribute("courses");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Teacher Dashboard</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

</head>

<body>
<div style="padding:15px 20px; text-align:right;">
    <a href="${pageContext.request.contextPath}/teacher/profile">
        My Profile
    </a>
</div>


<header class="topbar">

    <strong>AR Learning System</strong>

    <div>
        Welcome, <%= user.getName() %>
        &nbsp; | &nbsp;

        <a href="${pageContext.request.contextPath}/logout">
            Logout
        </a>
    </div>

</header>

<main class="dashboard">

    <section class="dashboard-header">

        <h1>Teacher Dashboard</h1>

        <p>
            Manage your courses and educational content.
        </p>

    </section>

    <section>

        <h2>My Courses</h2>

        <p>
            <a class="button" href="${pageContext.request.contextPath}/teacher/course/create">
                + Add Course
            </a>
        </p>

        <div class="course-grid">

            <%
                if (courses == null || courses.isEmpty()) {
            %>

                <div class="empty-state">
                    You have not created any courses yet.
                </div>

            <%
                } else {

                    for (Course course : courses) {
            %>

                <article class="course-card">

                    <div class="course-cover-wrap">
                        <img
                            class="course-cover"
                            src="https://images.unsplash.com/photo-1522202176988-66273c2fd55f?auto=format&fit=crop&w=900&q=80"
                            alt="Course"
                            onerror="this.src='https://placehold.co/900x500/4f46e5/ffffff?text=Course';">
                    </div>

                    <div class="course-card-content">

                    <h3>
                        <%= course.getTitle() %>
                    </h3>

                    <p>
                        <%= course.getDescription() %>
                    </p>

                    <p>
                        <strong>Subject:</strong>
                        <%= course.getSubject() %>
                    </p>

                    <p>
                        <strong>Status:</strong>
                        <%= course.getStatus() %>
                    </p>

                    <a class="button"
                       href="${pageContext.request.contextPath}/teacher/course?id=<%= course.getCourseId() %>">
                        Manage Course
                    </a>

                    </div>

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
