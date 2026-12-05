<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.ARResource" %>

<%
    ARResource resource =
            (ARResource) request.getAttribute("arResource");

    if (resource == null) {
        response.sendError(404, "AR resource not found.");
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title><%= resource.getTitle() %> - AR Learning</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/ar-viewer.css">

    <script type="module"
            src="https://ajax.googleapis.com/ajax/libs/model-viewer/4.3.1/model-viewer.min.js">
    </script>
</head>

<body>

<div class="ar-page">

    <div class="ar-header">

        <div>
            <span class="ar-kicker">AUGMENTED REALITY LAB</span>

            <h1><%= resource.getTitle() %></h1>

            <p>
                Explore the interactive educational 3D model.
                Rotate, zoom and launch AR when supported.
            </p>
        </div>

        <a href="<%= request.getContextPath() %>/student/dashboard"
           class="btn btn-secondary">
            Back to Dashboard
        </a>

    </div>

    <div class="ar-viewer-card">

        <model-viewer
            id="arModel"
            src="<%= request.getContextPath() %>/<%= resource.getResourceUrl() %>"
            alt="<%= resource.getTitle() %>"
            ar
            ar-modes="webxr scene-viewer quick-look"
            camera-controls
            auto-rotate
            shadow-intensity="1"
            exposure="1"
            environment-image="neutral"
            touch-action="pan-y">

            <button slot="ar-button"
                    class="ar-button">
                View in AR
            </button>

        </model-viewer>

    </div>

    <div class="ar-info-grid">

        <div class="ar-info-card">
            <span class="ar-info-label">RESOURCE TYPE</span>
            <strong><%= resource.getResourceType() %></strong>
        </div>

        <div class="ar-info-card">
            <span class="ar-info-label">INTERACTION</span>
            <strong>Rotate · Zoom · AR</strong>
        </div>

        <div class="ar-info-card">
            <span class="ar-info-label">STATUS</span>
            <strong><%= resource.getStatus() %></strong>
        </div>

    </div>

    <div class="ar-instructions">

        <h2>How to use</h2>

        <ul>
            <li>Drag the model to rotate it.</li>
            <li>Use pinch or mouse wheel to zoom.</li>
            <li>On a supported phone, tap <strong>View in AR</strong>.</li>
            <li>Move your phone around to place the model.</li>
        </ul>

    </div>

</div>

</body>
</html>
