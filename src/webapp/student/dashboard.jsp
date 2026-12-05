<%@ page contentType="text/html;charset=UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>

<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Lesson" %>
<%@ page import="com.areducation.model.Progress" %>
<%@ page import="com.areducation.model.User" %>

<%
    User user =
            (User) request.getAttribute("user");

    List<Course> enrolledCourses =
            (List<Course>)
                    request.getAttribute("enrolledCourses");

    List<Course> availableCourses =
            (List<Course>)
                    request.getAttribute("availableCourses");

    Map<Integer, List<Lesson>> lessonsByCourse =
            (Map<Integer, List<Lesson>>)
                    request.getAttribute("lessonsByCourse");

    Map<Integer, Progress> progressByLesson =
            (Map<Integer, Progress>)
                    request.getAttribute("progressByLesson");

    Map<Integer, String> enrollmentStatusByCourse =
            (Map<Integer, String>)
                    request.getAttribute("enrollmentStatusByCourse");
%>

<!DOCTYPE html>

<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Student Dashboard</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

</head>

<body>
<div style="padding:15px 20px; text-align:right;">
    <a href="${pageContext.request.contextPath}/student/profile">
        My Profile
    </a>
</div>


<header class="topbar">

    <div>
        <strong>AR Learning System</strong>
    </div>

    <div>

        <span>
            Welcome, <%= user.getName() %>
        </span>

        &nbsp; | &nbsp;

        <a href="${pageContext.request.contextPath}/student/enrollments">
            My Courses
        </a>

        &nbsp; | &nbsp;

        <a href="${pageContext.request.contextPath}/logout">
            Logout
        </a>

    </div>

</header>


<main class="dashboard">

    <section class="dashboard-header">

        <h1>Student Dashboard</h1>

        <p>
            Continue your AR-based learning journey.
        </p>

    </section>


    <!-- ========================= -->
    <!-- MY LEARNING -->
    <!-- ========================= -->

    <section>

        <h2>My Learning</h2>

        <div class="course-grid">

            <%
                if (enrolledCourses == null
                        || enrolledCourses.isEmpty()) {
            %>

                <div class="empty-state">

                    <h3>No enrolled courses yet</h3>

                    <p>
                        Enroll in a published course to
                        start learning.
                    </p>

                    <a class="button"
                       href="${pageContext.request.contextPath}/student/enrollments">

                        Browse Courses

                    </a>

                </div>

            <%
                } else {

                    for (Course course : enrolledCourses) {

                        int courseId =
                                course.getCourseId();

                        List<Lesson> lessons =
                                lessonsByCourse.get(courseId);

                        if (lessons == null) {
                            lessons =
                                    java.util.Collections.emptyList();
                        }

                        double totalProgress = 0;

                        int completedLessons = 0;

                        int totalLessons =
                                lessons.size();

                        int nextLessonId = -1;

                        String nextLessonTitle =
                                null;

                        for (Lesson lesson : lessons) {

                            Progress progress =
                                    progressByLesson.get(
                                            lesson.getLessonId());

                            double percentage = 0;

                            if (progress != null) {

                                percentage =
                                        progress.getCompletionPercentage();

                                if (percentage >= 100) {
                                    completedLessons++;
                                }
                            }

                            totalProgress += percentage;

                            if (nextLessonId == -1
                                    && percentage < 100) {

                                nextLessonId =
                                        lesson.getLessonId();

                                nextLessonTitle =
                                        lesson.getTitle();
                            }
                        }

                        double coursePercentage = 0;

                        if (totalLessons > 0) {

                            coursePercentage =
                                    totalProgress
                                            / totalLessons;
                        }

                        if (coursePercentage > 100) {
                            coursePercentage = 100;
                        }

                        boolean completed =
                                totalLessons > 0
                                && completedLessons
                                    == totalLessons;

                        String enrollmentStatus =
                                enrollmentStatusByCourse.get(
                                        courseId);
            %>

                <article class="course-card">

                    <div class="course-card-content">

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


                        <!-- COURSE PROGRESS -->

                        <div>

                            <p>

                                <strong>
                                    Course Progress
                                </strong>

                                <span style="float:right;">

                                    <%= String.format(
                                            "%.0f",
                                            coursePercentage) %>%

                                </span>

                            </p>

                            <div class="progress-track">

                                <div class="progress-bar"
                                     style="width:<%= coursePercentage %>%">
                                </div>

                            </div>

                        </div>


                        <p>

                            <strong>
                                Lessons:
                            </strong>

                            <%= completedLessons %>
                            /
                            <%= totalLessons %>
                            completed

                        </p>


                        <!-- ENROLLMENT STATUS -->

                        <p>

                            <strong>
                                Enrollment:
                            </strong>

                            <span class="status-badge
                                status-<%= enrollmentStatus
                                    == null
                                    ? "active"
                                    : enrollmentStatus
                                        .toLowerCase()
                                        .replace("_", "-") %>">

                                <%= enrollmentStatus == null
                                        ? "ACTIVE"
                                        : enrollmentStatus %>

                            </span>

                        </p>


                        <!-- ========================= -->
                        <!-- CONTINUE LEARNING -->
                        <!-- ========================= -->

                        <div style="
                            margin-top:24px;
                            padding:20px;
                            border:1px solid #e5e7eb;
                            border-radius:12px;
                        ">

                            <h4 style="margin-top:0;">
                                Continue Learning
                            </h4>

                            <% if (completed) { %>

                                <div class="alert success">
                                    Course completed!
                                </div>

                                <a class="button"
                                   href="${pageContext.request.contextPath}/student/course?id=<%= courseId %>">

                                    Review Course

                                </a>

                            <% } else if (nextLessonId > 0) { %>

                                <p style="margin-bottom:6px;">

                                    <strong>
                                        <%= nextLessonTitle %>
                                    </strong>

                                </p>

                                <%
                                    Progress nextProgress =
                                            progressByLesson.get(
                                                    nextLessonId);

                                    double nextPercentage = 0;

                                    String nextStatus =
                                            "NOT_STARTED";

                                    if (nextProgress != null) {
                                        nextPercentage =
                                                nextProgress
                                                        .getCompletionPercentage();

                                        nextStatus =
                                                nextProgress.getStatus();
                                    }
                                %>

                                <p style="margin-top:0;">

                                    <%= String.format(
                                            "%.0f",
                                            nextPercentage) %>%
                                    complete

                                    &nbsp; • &nbsp;

                                    <%= nextStatus
                                            .replace("_", " ") %>

                                </p>

                                <div class="progress-track">

                                    <div class="progress-bar"
                                         style="width:<%= nextPercentage %>%">
                                    </div>

                                </div>

                                <div style="margin-top:14px;">

                                    <a class="button"
                                       href="${pageContext.request.contextPath}/student/course?id=<%= courseId %>">

                                        Continue Learning

                                    </a>

                                </div>

                            <% } else { %>

                                <p>
                                    No lessons are available yet.
                                </p>

                            <% } %>

                        </div>
                    </div>

                </article>

            <%
                    }
                }
            %>

        </div>

    </section>


    <!-- ========================= -->
    <!-- AVAILABLE COURSES -->
    <!-- ========================= -->

    <section>

        <h2>Available Courses</h2>

        <div class="course-grid">

            <%
                if (availableCourses == null
                        || availableCourses.isEmpty()) {
            %>

                <div class="empty-state">

                    <p>
                        You are already enrolled in all
                        currently published courses.
                    </p>

                    <a class="button"
                       href="${pageContext.request.contextPath}/student/enrollments">

                        Manage Enrollments

                    </a>

                </div>

            <%
                } else {

                    for (Course course : availableCourses) {
            %>

                <article class="course-card">

                    <div class="course-card-content">

                        <h3>
                            <%= course.getTitle() %>
                        </h3>

                        <p>

                            <strong>
                                Subject:
                            </strong>

                            <%= course.getSubject() %>

                        </p>

                        <p>
                            <%= course.getDescription() == null
                                    ? ""
                                    : course.getDescription() %>
                        </p>

                        <a class="button"
                           href="${pageContext.request.contextPath}/student/enrollments">

                            Enroll Now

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
