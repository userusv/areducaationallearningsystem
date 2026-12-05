<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.areducation.model.Course" %>
<%@ page import="com.areducation.model.Lesson" %>
<%@ page import="com.areducation.model.Progress" %>
<%@ page import="com.areducation.model.ARResource" %>
<%@ page import="com.areducation.model.Quiz" %>

<%
    Course course =
            (Course) request.getAttribute("course");

    List<Lesson> lessons =
            (List<Lesson>) request.getAttribute("lessons");

    Map<Integer, Progress> progressByLesson =
            (Map<Integer, Progress>)
                    request.getAttribute("progressByLesson");

    Map<Integer, List<ARResource>> arByLesson =
            (Map<Integer, List<ARResource>>)
                    request.getAttribute("arByLesson");

    Map<Integer, List<Quiz>> quizzesByLesson =
            (Map<Integer, List<Quiz>>)
                    request.getAttribute("quizzesByLesson");

    Integer courseProgress =
            (Integer) request.getAttribute("courseProgress");

    if (courseProgress == null) {
        courseProgress = 0;
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>
        <%= course.getTitle() %> - AR Learning
    </title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/student-learning.css">

</head>

<body>

<header class="student-topbar">

    <div class="student-brand">
        <span class="brand-icon">AR</span>

        <div>
            <strong>AR Learning System</strong>
            <small>Student Learning Workspace</small>
        </div>
    </div>

    <a class="student-nav-link"
       href="<%= request.getContextPath() %>/student/dashboard">
        ← Dashboard
    </a>

</header>


<main class="learning-page">

    <!-- COURSE HEADER -->

    <section class="learning-hero">

        <div class="hero-content">

            <span class="eyebrow">
                COURSE
            </span>

            <h1>
                <%= course.getTitle() %>
            </h1>

            <p class="hero-description">
                <%= course.getDescription() %>
            </p>

            <div class="course-meta">

                <span>
                    Subject:
                    <strong><%= course.getSubject() %></strong>
                </span>

                <span>
                    Lessons:
                    <strong>
                        <%= lessons == null ? 0 : lessons.size() %>
                    </strong>
                </span>

                <span>
                    Progress:
                    <strong><%= courseProgress %>%</strong>
                </span>

            </div>

        </div>

        <div class="hero-progress">

            <div class="progress-circle"
                 style="--progress:<%= courseProgress %>%;">

                <span><%= courseProgress %>%</span>

            </div>

            <span>Course Progress</span>

        </div>

    </section>


    <!-- COURSE PROGRESS -->

    <section class="course-progress-card">

        <div class="progress-heading">

            <div>
                <span class="section-label">
                    OVERALL PROGRESS
                </span>

                <h2>
                    Keep learning
                </h2>
            </div>

            <strong>
                <%= courseProgress %>%
            </strong>

        </div>

        <div class="learning-progress-track">

            <div class="learning-progress-fill"
                 style="width:<%= courseProgress %>%;">
            </div>

        </div>

    </section>


    <!-- LESSONS -->

    <section class="learning-section">

        <div class="section-heading">

            <div>
                <span class="section-label">
                    COURSE CONTENT
                </span>

                <h2>
                    Lessons & Learning Activities
                </h2>

                <p>
                    Open a lesson to continue learning,
                    explore AR resources, and complete quizzes.
                </p>
            </div>

            <span class="lesson-count">
                <%= lessons == null ? 0 : lessons.size() %> lessons
            </span>

        </div>


        <%
            if (lessons == null || lessons.isEmpty()) {
        %>

            <div class="learning-empty">

                <div class="empty-icon">
                    📚
                </div>

                <h3>
                    No lessons available yet
                </h3>

                <p>
                    Your teacher has not added lessons to this
                    course yet.
                </p>

            </div>

        <%
            } else {

                int lessonNumber = 0;

                for (Lesson lesson : lessons) {

                    lessonNumber++;

                    Progress progress =
                            progressByLesson.get(
                                    lesson.getLessonId()
                            );

                    double percentage = 0;

                    String status = "NOT_STARTED";

                    if (progress != null) {

                        percentage =
                                progress.getCompletionPercentage();

                        status =
                                progress.getStatus();
                    }

                    List<ARResource> resources =
                            arByLesson.get(
                                    lesson.getLessonId()
                            );

                    List<Quiz> quizzes =
                            quizzesByLesson.get(
                                    lesson.getLessonId()
                            );

                    if (resources == null) {
                        resources = java.util.Collections.emptyList();
                    }

                    if (quizzes == null) {
                        quizzes = java.util.Collections.emptyList();
                    }

                    String statusLabel =
                            status.replace("_", " ");
        %>


        <details class="lesson-panel"
                 <%= lessonNumber == 1 ? "open" : "" %>>

            <summary class="lesson-summary">

                <div class="lesson-number">
                    <%= lessonNumber %>
                </div>

                <div class="lesson-summary-main">

                    <div class="lesson-title-row">

                        <h3>
                            <%= lesson.getTitle() %>
                        </h3>

                        <span class="status-pill
                            <%= "COMPLETED".equals(status)
                                ? "status-completed"
                                : "IN_PROGRESS".equals(status)
                                    ? "status-progress"
                                    : "status-not-started" %>">

                            <%= statusLabel %>

                        </span>

                    </div>

                    <p>
                        <%= lesson.getDescription() %>
                    </p>

                    <div class="mini-progress-row">

                        <div class="mini-progress-track">

                            <div class="mini-progress-fill"
                                 style="width:<%= percentage %>%;"></div>

                        </div>

                        <strong>
                            <%= String.format("%.0f", percentage) %>%
                        </strong>

                    </div>

                </div>

                <div class="lesson-arrow">
                    ›
                </div>

            </summary>


            <div class="lesson-panel-body">


                <!-- LESSON CONTENT -->

                <div class="lesson-learning-content">

                    <div class="lesson-image-wrap">

                        <img
                            class="lesson-image"
                            src="https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=1200&q=85"
                            alt="Learning content for <%= lesson.getTitle() %>"
                            onerror="this.src='https://placehold.co/1200x600/0f172a/ffffff?text=Lesson+Content';">

                    </div>

                    <div class="lesson-description">

                        <span class="section-label">
                            LESSON
                        </span>

                        <h3>
                            <%= lesson.getTitle() %>
                        </h3>

                        <p>
                            <%= lesson.getDescription() %>
                        </p>

                        <% if (lesson.getContent() != null
                                && !lesson.getContent().isBlank()) { %>

                            <div class="lesson-content-text">
                                <%= lesson.getContent() %>
                            </div>

                        <% } %>

                        <div class="lesson-progress-box">

                            <div>

                                <span>
                                    Your Progress
                                </span>

                                <strong>
                                    <%= String.format("%.0f", percentage) %>%
                                </strong>

                            </div>

                            <div class="learning-progress-track">

                                <div class="learning-progress-fill"
                                     style="width:<%= percentage %>%;"></div>

                            </div>

                        </div>

                        <a class="learning-primary-button"
                           href="<%= request.getContextPath() %>/student/lesson?id=<%= lesson.getLessonId() %>">

                            <%= "COMPLETED".equals(status)
                                ? "Review Lesson"
                                : "Continue Learning" %>

                            <span>→</span>

                        </a>

                    </div>

                </div>


                <!-- AR CONTENT -->

                <div class="activity-section">

                    <div class="activity-heading">

                        <div class="activity-icon ar-icon">
                            AR
                        </div>

                        <div>
                            <h3>
                                Augmented Reality
                            </h3>

                            <p>
                                Interactive AR resources for this lesson.
                            </p>
                        </div>

                        <span class="activity-count">
                            <%= resources.size() %>
                        </span>

                    </div>


                    <%
                        if (resources.isEmpty()) {
                    %>

                        <div class="activity-empty">
                            No AR resources available for this lesson.
                        </div>

                    <%
                        } else {

                            for (ARResource resource : resources) {
                    %>

                        <article class="activity-card ar-activity-card">

                            <div class="activity-card-icon">
                                ◈
                            </div>

                            <div class="activity-card-content">

                                <h4>
                                    <%= resource.getTitle() %>
                                </h4>

                                <p>
                                    <%= resource.getDescription() %>
                                </p>

                                <div class="activity-meta">

                                    <span>
                                        <strong>Type:</strong>
                                        <%= resource.getResourceType() %>
                                    </span>

                                    <span>
                                        <strong>Marker:</strong>
                                        <%= resource.getMarkerCode() %>
                                    </span>

                                </div>

                            </div>

                            <div>

                                <a class="activity-button"
                                   href="<%= request.getContextPath() %>/student/ar?id=<%= resource.getArId() %>">

                                    Launch AR

                                </a>

                            </div>

                        </article>

                    <%
                            }
                        }
                    %>

                </div>


                <!-- QUIZZES -->

                <div class="activity-section">

                    <div class="activity-heading">

                        <div class="activity-icon quiz-icon">
                            ?
                        </div>

                        <div>
                            <h3>
                                Lesson Quizzes
                            </h3>

                            <p>
                                Test your understanding of this lesson.
                            </p>
                        </div>

                        <span class="activity-count">
                            <%= quizzes.size() %>
                        </span>

                    </div>


                    <%
                        if (quizzes.isEmpty()) {
                    %>

                        <div class="activity-empty">
                            No quizzes available for this lesson.
                        </div>

                    <%
                        } else {

                            for (Quiz quiz : quizzes) {
                    %>

                        <article class="activity-card quiz-activity-card">

                            <div class="activity-card-icon">
                                ✓
                            </div>

                            <div class="activity-card-content">

                                <h4>
                                    <%= quiz.getTitle() %>
                                </h4>

                                <p>
                                    <%= quiz.getDescription() %>
                                </p>

                                <div class="activity-meta">

                                    <span>
                                        <strong>Time:</strong>
                                        <%= quiz.getTimeLimit() %> minutes
                                    </span>

                                    <span>
                                        <strong>Pass:</strong>
                                        <%= quiz.getPassingScore() %>%
                                    </span>

                                </div>

                            </div>

                            <div>

                                <a class="activity-button quiz-button"
                                   href="<%= request.getContextPath() %>/student/quiz?id=<%= quiz.getQuizId() %>">

                                    Take Quiz

                                </a>

                            </div>

                        </article>

                    <%
                            }
                        }
                    %>

                </div>


            </div>

        </details>


        <%
                }
            }
        %>

    </section>


    <div class="bottom-navigation">

        <a class="secondary-learning-button"
           href="<%= request.getContextPath() %>/student/dashboard">

            ← Back to Dashboard

        </a>

    </div>

</main>

</body>
</html>
