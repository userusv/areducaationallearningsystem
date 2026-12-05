<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="com.areducation.model.User" %>

<%
    User user = (User) request.getAttribute("user");

    if (user == null) {
        user = (User) session.getAttribute("user");
    }

    String error = (String) request.getAttribute("error");
    String success = request.getParameter("success");

    if (user == null) {
        response.sendRedirect(
                request.getContextPath() + "/login"
        );
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Profile - AR Learning System</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f4f7fb;
            color: #172033;
        }

        .topbar {
            background: #111827;
            color: white;
            padding: 16px 30px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .brand {
            font-size: 20px;
            font-weight: bold;
        }

        .nav {
            display: flex;
            gap: 10px;
            align-items: center;
        }

        .nav a {
            color: white;
            text-decoration: none;
            padding: 9px 13px;
            border-radius: 7px;
        }

        .nav a:hover {
            background: #374151;
        }

        .container {
            max-width: 900px;
            margin: 45px auto;
            padding: 0 20px;
        }

        .welcome {
            margin-bottom: 25px;
        }

        .welcome h1 {
            margin-bottom: 8px;
        }

        .card {
            background: white;
            border-radius: 14px;
            padding: 30px;
            box-shadow: 0 5px 25px rgba(0,0,0,.08);
        }

        .profile-header {
            display: flex;
            align-items: center;
            gap: 20px;
            padding-bottom: 25px;
            margin-bottom: 25px;
            border-bottom: 1px solid #e5e7eb;
        }

        .avatar {
            width: 72px;
            height: 72px;
            border-radius: 50%;
            background: #2563eb;
            color: white;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            font-weight: bold;
        }

        .profile-header h2 {
            margin: 0 0 6px;
        }

        .role {
            display: inline-block;
            padding: 5px 10px;
            background: #dbeafe;
            color: #1d4ed8;
            border-radius: 20px;
            font-size: 13px;
            font-weight: bold;
        }

        .message {
            padding: 12px 15px;
            border-radius: 8px;
            margin-bottom: 20px;
        }

        .error {
            background: #fee2e2;
            color: #991b1b;
        }

        .success {
            background: #dcfce7;
            color: #166534;
        }

        label {
            display: block;
            margin: 18px 0 7px;
            font-weight: bold;
        }

        input {
            width: 100%;
            padding: 12px;
            border: 1px solid #d1d5db;
            border-radius: 8px;
            font-size: 15px;
        }

        input:focus {
            outline: none;
            border-color: #2563eb;
        }

        .button {
            margin-top: 25px;
            padding: 12px 20px;
            border: 0;
            border-radius: 8px;
            background: #2563eb;
            color: white;
            font-size: 15px;
            font-weight: bold;
            cursor: pointer;
        }

        .button:hover {
            background: #1d4ed8;
        }

        .info {
            margin-top: 25px;
            padding: 15px;
            background: #f8fafc;
            border-radius: 8px;
            color: #475569;
        }
    </style>
</head>

<body>

<div class="topbar">
    <div class="brand">AR Educational Learning System</div>

    <div class="nav">
        <a href="<%= request.getContextPath() %>/student/dashboard">
            Dashboard
        </a>

        <a href="<%= request.getContextPath() %>/student/profile">
            Profile
        </a>

        <a href="<%= request.getContextPath() %>/logout">
            Logout
        </a>
    </div>
</div>

<div class="container">

    <div class="welcome">
        <h1>My Profile</h1>
        <p>Manage your student account information.</p>
    </div>

    <div class="card">

        <div class="profile-header">

            <div class="avatar">
                <%= user.getName() != null && !user.getName().isBlank()
                        ? user.getName().substring(0, 1).toUpperCase()
                        : "S" %>
            </div>

            <div>
                <h2><%= user.getName() %></h2>
                <span class="role">STUDENT</span>
            </div>

        </div>

        <% if (success != null) { %>
            <div class="message success">
                Profile updated successfully.
            </div>
        <% } %>

        <% if (error != null) { %>
            <div class="message error">
                <%= error %>
            </div>
        <% } %>

        <form method="post"
              action="<%= request.getContextPath() %>/student/profile">

            <label for="name">Username / Full Name</label>

            <input
                type="text"
                id="name"
                name="name"
                value="<%= user.getName() == null ? "" : user.getName() %>"
                required
            >

            <label for="email">Email Address</label>

            <input
                type="email"
                id="email"
                name="email"
                value="<%= user.getEmail() == null ? "" : user.getEmail() %>"
                required
            >

            <label for="password">Password</label>

            <input
                type="password"
                id="password"
                name="password"
                minlength="6"
                placeholder="Enter your password"
                required
            >

            <button class="button" type="submit">
                Save Profile
            </button>
        </form>

        <div class="info">
            <strong>Account:</strong>
            #<%= user.getUserId() %>
            &nbsp; | &nbsp;
            <strong>Role:</strong>
            Student
        </div>

    </div>
</div>

</body>
</html>
