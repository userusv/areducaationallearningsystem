<%@ page contentType="text/html;charset=UTF-8" %>

<%
    Integer statusCode =
            (Integer) request.getAttribute("jakarta.servlet.error.status_code");

    String message =
            (String) request.getAttribute("jakarta.servlet.error.message");

    if (statusCode == null) {
        statusCode = 500;
    }

    if (message == null || message.isBlank()) {
        message = "Something went wrong while processing your request.";
    }

    String title;

    if (statusCode == 404) {
        title = "Page not found";
    } else if (statusCode == 403) {
        title = "Access denied";
    } else if (statusCode == 400) {
        title = "Bad request";
    } else {
        title = "Something went wrong";
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title><%= statusCode %> - AR Learning System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="error-page">

    <div class="error-page-card">

        <p class="error-code">
            <%= statusCode %>
        </p>

        <h1><%= title %></h1>

        <p class="subtitle">
            <%= message %>
        </p>

        <a class="button"
           href="<%= request.getContextPath() %>/login">
            Back to Login
        </a>

        <a class="button btn-secondary"
           href="<%= request.getContextPath() %>/">
            Home
        </a>

    </div>

</div>

</body>
</html>
