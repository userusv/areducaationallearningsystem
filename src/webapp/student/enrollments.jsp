<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Enrollment" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">

    <title>My Courses - AR Learning</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>

<body>

<div class="container">

    <header class="page-header">

        <div>
            <h1>My Courses</h1>
            <p>
                Enroll in published courses and manage your learning.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/student/dashboard">
            Back to Dashboard
        </a>

    </header>


    <%
        String success = request.getParameter("success");
        String error = request.getParameter("error");
    %>

    <% if ("enrolled".equals(success)) { %>

        <div class="alert success">
            Enrollment successful.
        </div>

    <% } %>


    <% if (error != null) { %>

        <div class="alert error">
            <%= java.net.URLDecoder.decode(
                    error,
                    java.nio.charset.StandardCharsets.UTF_8) %>
        </div>

    <% } %>


    <section class="card">

        <h2>My Enrollments</h2>

        <%
            List<Enrollment> enrollments =
                    (List<Enrollment>)
                            request.getAttribute("enrollments");

            List<Course> courses =
                    (List<Course>)
                            request.getAttribute("courses");
        %>


        <% if (enrollments == null || enrollments.isEmpty()) { %>

            <p>
                You are not enrolled in any course yet.
            </p>

        <% } else { %>

            <div class="course-grid">

                <% for (Enrollment enrollment : enrollments) {

                    Course enrolledCourse = null;

                    if (courses != null) {

                        for (Course course : courses) {

                            if (course.getCourseId()
                                    == enrollment.getCourseId()) {

                                enrolledCourse = course;
                                break;
                            }
                        }
                    }
                %>

                    <article class="card">

                        <h3>

                            <%= enrolledCourse != null
                                    ? enrolledCourse.getTitle()
                                    : "Course #"
                                    + enrollment.getCourseId() %>

                        </h3>

                        <p>
                            Status:
                            <strong>
                                <%= enrollment.getStatus() %>
                            </strong>
                        </p>


                        <% if ("ACTIVE".equalsIgnoreCase(
                                    enrollment.getStatus())
                                && enrolledCourse != null) { %>

                            <a class="button"
                               href="${pageContext.request.contextPath}/student/course?id=<%= enrolledCourse.getCourseId() %>">

                                Open Course

                            </a>

                        <% } %>

                    </article>

                <% } %>

            </div>

        <% } %>

    </section>


    <section class="card">

        <h2>Published Courses</h2>

        <div class="course-grid">

            <%
                Set<Integer> enrolledCourseIds =
                        (Set<Integer>)
                                request.getAttribute(
                                        "enrolledCourseIds");

                boolean foundAvailable = false;

                if (courses != null) {

                    for (Course course : courses) {

                        if (enrolledCourseIds != null
                                && enrolledCourseIds.contains(
                                        course.getCourseId())) {

                            continue;
                        }

                        foundAvailable = true;
            %>

                <article class="card">

                    <h3>
                        <%= course.getTitle() %>
                    </h3>

                    <p>
                        <strong>Subject:</strong>
                        <%= course.getSubject() %>
                    </p>

                    <p>
                        <%= course.getDescription() == null
                                ? ""
                                : course.getDescription() %>
                    </p>

                    <form method="post"
                          action="${pageContext.request.contextPath}/student/enrollments">

                        <input type="hidden"
                               name="courseId"
                               value="<%= course.getCourseId() %>">

                        <button type="submit"
                                class="button">

                            Enroll Now

                        </button>

                    </form>

                </article>

            <%
                    }
                }

                if (!foundAvailable) {
            %>

                <p>
                    No new published courses are available
                    for enrollment.
                </p>

            <% } %>

        </div>

    </section>

</div>

</body>
</html>
