<%@ page contentType="text/html;charset=UTF-8" %>

<%
    String error = (String) request.getAttribute("error");
    String name = (String) request.getAttribute("name");
    String email = (String) request.getAttribute("email");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register - AR Learning System</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/css/style.css">

    <style>
        .auth-container {
            max-width: 520px;
            margin: 60px auto;
        }

        .auth-card {
            padding: 32px;
            border-radius: 18px;
        }

        .auth-card h1 {
            margin-bottom: 8px;
        }

        .auth-card p {
            margin-bottom: 24px;
        }

        .auth-card input {
            width: 100%;
            box-sizing: border-box;
            padding: 12px;
            margin-top: 6px;
            margin-bottom: 16px;
            border-radius: 8px;
            border: 1px solid #ccc;
        }

        .auth-card button {
            width: 100%;
            padding: 13px;
            border: 0;
            border-radius: 8px;
            cursor: pointer;
        }

        .error-message {
            padding: 12px;
            margin-bottom: 18px;
            border-radius: 8px;
            background: #ffe5e5;
            color: #9b1c1c;
        }

        .role-note {
            padding: 12px;
            border-radius: 8px;
            background: #f2f6ff;
            margin-bottom: 18px;
        }
    </style>
</head>

<body>

<div class="auth-container">

    <div class="card auth-card">

        <h1>Create Student Account</h1>

        <p>
            Register for the AR-Based Educational Learning System.
        </p>

        <div class="role-note">
            Public registration creates a <strong>Student</strong> account.
            Teacher and Admin accounts are managed separately.
        </div>

        <% if (error != null) { %>
            <div class="error-message">
                <%= error %>
            </div>
        <% } %>

        <form method="post"
              action="<%= request.getContextPath() %>/register">

            <label for="name">
                Full Name
            </label>

            <input type="text"
                   id="name"
                   name="name"
                   value="<%= name == null ? "" : name %>"
                   placeholder="Enter your full name"
                   maxlength="100"
                   required>


            <label for="email">
                Email
            </label>

            <input type="email"
                   id="email"
                   name="email"
                   value="<%= email == null ? "" : email %>"
                   placeholder="student@example.com"
                   maxlength="150"
                   required>


            <label for="password">
                Password
            </label>

            <input type="password"
                   id="password"
                   name="password"
                   placeholder="At least 6 characters"
                   minlength="6"
                   required>


            <label for="confirmPassword">
                Confirm Password
            </label>

            <input type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   placeholder="Repeat your password"
                   minlength="6"
                   required>


            <button type="submit">
                Create Student Account
            </button>

        </form>

        <p style="margin-top:20px;">
            Already have an account?
            <a href="<%= request.getContextPath() %>/login.jsp">
                Login
            </a>
        </p>

    </div>

</div>

<script>
    const form = document.querySelector("form");

    form.addEventListener("submit", function(event) {

        const password =
            document.getElementById("password").value;

        const confirmPassword =
            document.getElementById("confirmPassword").value;

        if (password !== confirmPassword) {
            event.preventDefault();
            alert("Passwords do not match.");
        }
    });
</script>

</body>
</html>
