<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.areducation.model.ARResource" %>

<%
    ARResource resource =
            (ARResource) request.getAttribute("arResource");

    if (resource == null) {
        response.sendError(
                HttpServletResponse.SC_NOT_FOUND,
                "AR resource not available."
        );
        return;
    }

    String modelUrl = resource.getResourceUrl();

    String arBackUrl;
    String arBackText;

    Object lessonIdObject =
            request.getAttribute("lessonId");

    Object courseIdObject =
            request.getAttribute("courseId");

    if (courseIdObject != null
            && !courseIdObject.toString().isBlank()) {

        arBackUrl =
                request.getContextPath()
                + "/student/course?id="
                + courseIdObject;

        arBackText = "Back to Course";

    } else if (lessonIdObject != null
            && !lessonIdObject.toString().isBlank()) {

        arBackUrl =
                request.getContextPath()
                + "/student/course?id="
                + courseIdObject;

        arBackText = "Back to Course";

    } else {

        arBackUrl =
                request.getContextPath()
                + "/student/dashboard";

        arBackText = "Back to Dashboard";
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta
        name="viewport"
        content="width=device-width,
                 initial-scale=1.0,
                 maximum-scale=1.0,
                 user-scalable=no">

    <title>
        <%= resource.getTitle() %> | AR Learning
    </title>

    <!-- Real Google model-viewer -->
    <script
        type="module"
        src="https://ajax.googleapis.com/ajax/libs/model-viewer/4.1.0/model-viewer.min.js">
    </script>

    <style>

        * {
            box-sizing: border-box;
        }

        html,
        body {
            margin: 0;
            min-height: 100%;
            font-family:
                Inter,
                system-ui,
                -apple-system,
                BlinkMacSystemFont,
                "Segoe UI",
                sans-serif;
            background:
                radial-gradient(
                    circle at top,
                    #182642 0%,
                    #080d18 45%,
                    #050811 100%
                );
            color: #f5f7fb;
        }

        body {
            min-height: 100vh;
        }

        .topbar {
            width: 100%;
            padding: 18px 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 20px;
            border-bottom: 1px solid rgba(255,255,255,.09);
            background: rgba(7,12,23,.82);
            backdrop-filter: blur(18px);
            position: sticky;
            top: 0;
            z-index: 20;
        }

        .back-link {
            color: #dbe7ff;
            text-decoration: none;
            font-weight: 600;
            padding: 10px 15px;
            border-radius: 10px;
            background: rgba(255,255,255,.07);
            border: 1px solid rgba(255,255,255,.10);
        }

        .back-link:hover {
            background: rgba(255,255,255,.13);
        }

        .brand {
            font-size: 14px;
            font-weight: 800;
            letter-spacing: .08em;
            text-transform: uppercase;
            opacity: .75;
        }

        main {
            width: min(1180px, calc(100% - 32px));
            margin: 28px auto 60px;
        }

        .hero {
            margin-bottom: 20px;
        }

        .eyebrow {
            color: #77b7ff;
            font-size: 13px;
            font-weight: 800;
            letter-spacing: .12em;
            text-transform: uppercase;
            margin-bottom: 8px;
        }

        h1 {
            margin: 0 0 10px;
            font-size: clamp(28px, 5vw, 46px);
            line-height: 1.05;
        }

        .description {
            max-width: 800px;
            color: #aebbd0;
            line-height: 1.7;
            margin: 0;
        }

        .viewer-card {
            overflow: hidden;
            border-radius: 24px;
            border: 1px solid rgba(255,255,255,.10);
            background: rgba(13,20,35,.82);
            box-shadow: 0 25px 80px rgba(0,0,0,.35);
        }

        .viewer-header {
            padding: 18px 20px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 16px;
            border-bottom: 1px solid rgba(255,255,255,.08);
        }

        .viewer-title {
            font-weight: 800;
        }

        .status {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            color: #9ee6ba;
            font-size: 13px;
            font-weight: 700;
        }

        .status-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background: #55d98a;
            box-shadow: 0 0 12px #55d98a;
        }

        model-viewer {
            width: 100%;
            height: min(68vh, 680px);
            min-height: 420px;
            background:
                radial-gradient(
                    circle at center,
                    #243554 0%,
                    #111a2c 42%,
                    #080d18 100%
                );
        }

        .ar-button {
            position: absolute;
            bottom: 24px;
            left: 50%;
            transform: translateX(-50%);

            border: 0;
            border-radius: 999px;
            padding: 14px 24px;

            background: #ffffff;
            color: #101522;

            font-weight: 800;
            font-size: 15px;

            box-shadow:
                0 12px 35px rgba(0,0,0,.35);

            cursor: pointer;
        }

        .controls {
            display: grid;
            grid-template-columns:
                repeat(4, minmax(0, 1fr));
            gap: 10px;
            padding: 16px;
            border-top: 1px solid rgba(255,255,255,.08);
        }

        .control {
            border: 1px solid rgba(255,255,255,.10);
            background: rgba(255,255,255,.06);
            color: #eaf0fb;
            border-radius: 12px;
            padding: 12px;
            cursor: pointer;
            font-weight: 700;
        }

        .control:hover {
            background: rgba(255,255,255,.12);
        }

        .info-grid {
            display: grid;
            grid-template-columns:
                repeat(3, minmax(0, 1fr));
            gap: 14px;
            margin-top: 18px;
        }

        .info-card {
            padding: 20px;
            border-radius: 18px;
            border: 1px solid rgba(255,255,255,.08);
            background: rgba(13,20,35,.75);
        }

        .info-card h3 {
            margin: 0 0 8px;
            font-size: 15px;
        }

        .info-card p {
            margin: 0;
            color: #9eabc0;
            line-height: 1.6;
            font-size: 14px;
        }

        .instructions {
            margin-top: 18px;
            padding: 20px;
            border-radius: 18px;
            background:
                linear-gradient(
                    135deg,
                    rgba(74,129,255,.14),
                    rgba(80,200,160,.08)
                );
            border: 1px solid rgba(105,160,255,.18);
        }

        .instructions h2 {
            margin: 0 0 8px;
            font-size: 17px;
        }

        .instructions p {
            margin: 0;
            color: #b7c3d7;
            line-height: 1.7;
        }

        .error-box {
            display: none;
            margin: 18px;
            padding: 15px;
            border-radius: 12px;
            background: rgba(220,60,60,.12);
            border: 1px solid rgba(255,90,90,.25);
            color: #ffb5b5;
        }

        @media (max-width: 760px) {

            .topbar {
                padding: 14px 16px;
            }

            main {
                width: min(100% - 20px, 1180px);
                margin-top: 18px;
            }

            model-viewer {
                height: 58vh;
                min-height: 360px;
            }

            .controls {
                grid-template-columns:
                    repeat(2, minmax(0, 1fr));
            }

            .info-grid {
                grid-template-columns: 1fr;
            }

            .brand {
                display: none;
            }
        }

    </style>

</head>

<body>

<header class="topbar">

    <a
        class="back-link"
        href="<%= arBackUrl %>">
        ← <%= arBackText %>
    </a>

    <div class="brand">
        AR Educational Learning System
    </div>

</header>


<main>

    <section class="hero">

        <div class="eyebrow">
            Augmented Reality Learning
        </div>

        <h1>
            <%= resource.getTitle() %>
        </h1>

        <% if (resource.getDescription() != null
                && !resource.getDescription().isBlank()) { %>

            <p class="description">
                <%= resource.getDescription() %>
            </p>

        <% } %>

    </section>


    <section class="viewer-card">

        <div class="viewer-header">

            <div class="viewer-title">
                Interactive 3D Model
            </div>

            <div class="status">
                <span class="status-dot"></span>
                Live Model
            </div>

        </div>


        <% if (modelUrl != null
                && !modelUrl.isBlank()) { %>

            <model-viewer
                id="anatomyModel"
                src="<%= modelUrl %>"
                alt="<%= resource.getTitle() %>"
                camera-controls
                touch-action="pan-y"
                auto-rotate
                rotation-per-second="20deg"
                shadow-intensity="1"
                exposure="1"
                environment-image="neutral"
                ar
                ar-modes="webxr scene-viewer quick-look">

                <button
                    slot="ar-button"
                    class="ar-button">
                    View in AR
                </button>

            </model-viewer>

        <% } else { %>

            <div
                style="
                    min-height:420px;
                    display:flex;
                    align-items:center;
                    justify-content:center;
                    color:#aebbd0;
                ">
                No 3D model URL is configured for this AR resource.
            </div>

        <% } %>


        <div class="controls">

            <button
                class="control"
                onclick="resetView()">
                Reset View
            </button>

            <button
                class="control"
                onclick="zoomIn()">
                Zoom In
            </button>

            <button
                class="control"
                onclick="zoomOut()">
                Zoom Out
            </button>

            <button
                class="control"
                onclick="toggleRotation(this)">
                Pause Rotation
            </button>

        </div>

        <div
            id="modelError"
            class="error-box">
            The 3D model could not be loaded.
            Check the model URL and internet connection.
        </div>

    </section>


    <section class="info-grid">

        <div class="info-card">
            <h3>🖱 Rotate</h3>
            <p>
                Drag the model with your mouse or finger
                to inspect the anatomy from different angles.
            </p>
        </div>

        <div class="info-card">
            <h3>🔍 Zoom</h3>
            <p>
                Scroll on desktop or pinch on mobile
                to inspect the model closely.
            </p>
        </div>

        <div class="info-card">
            <h3>📱 AR Mode</h3>
            <p>
                On a supported mobile device, tap
                View in AR to place the model into
                your real environment.
            </p>
        </div>

    </section>


    <% if (resource.getInstructions() != null
            && !resource.getInstructions().isBlank()) { %>

        <section class="instructions">

            <h2>
                Learning Instructions
            </h2>

            <p>
                <%= resource.getInstructions() %>
            </p>

        </section>

    <% } %>

</main>


<script>

    const viewer =
        document.getElementById("anatomyModel");

    let rotating = true;


    function resetView() {

        if (!viewer) return;

        viewer.cameraOrbit = "0deg 75deg 2.5m";
        viewer.cameraTarget = "auto auto auto";
    }


    function zoomIn() {

        if (!viewer) return;

        const current =
            parseFloat(viewer.fieldOfView) || 30;

        viewer.fieldOfView =
            Math.max(10, current - 5) + "deg";
    }


    function zoomOut() {

        if (!viewer) return;

        const current =
            parseFloat(viewer.fieldOfView) || 30;

        viewer.fieldOfView =
            Math.min(60, current + 5) + "deg";
    }


    function toggleRotation(button) {

        if (!viewer) return;

        rotating = !rotating;

        viewer.autoRotate = rotating;

        button.textContent =
            rotating
                ? "Pause Rotation"
                : "Start Rotation";
    }


    if (viewer) {

        viewer.addEventListener(
            "error",
            function () {

                const box =
                    document.getElementById("modelError");

                if (box) {
                    box.style.display = "block";
                }

            }
        );

        viewer.addEventListener(
            "load",
            function () {

                const box =
                    document.getElementById("modelError");

                if (box) {
                    box.style.display = "none";
                }

            }
        );
    }

</script>

</body>

</html>
