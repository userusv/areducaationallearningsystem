<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin Dashboard | AR Learning System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .admin-wrap{max-width:1250px;margin:30px auto;padding:0 18px}
        .admin-card{background:#fff;border-radius:14px;padding:22px;margin:20px 0;box-shadow:0 4px 18px #14233c12}
        .admin-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:14px}
        .admin-card label{display:block;font-weight:600;margin:8px 0 5px}
        .admin-card input,.admin-card select{width:100%;box-sizing:border-box;padding:10px;border:1px solid #ccd4df;border-radius:7px}
        .admin-btn{display:inline-block;border:0;border-radius:7px;padding:9px 12px;margin:4px 3px 4px 0;cursor:pointer;background:#214e9b;color:white;text-decoration:none}
        .admin-btn.secondary{background:#4b5563}.admin-btn.warning{background:#a64b15}
        .admin-notice{background:#edf7ed;border:1px solid #b7dfb9;padding:12px;border-radius:8px}
        .admin-search{display:flex;gap:8px;max-width:520px}.admin-search input{flex:1}
        .admin-table-wrap{overflow-x:auto}.admin-table{width:100%;border-collapse:collapse}
        .admin-table th,.admin-table td{text-align:left;vertical-align:top;padding:12px 10px;border-bottom:1px solid #e4e8ef}
        .admin-table th{background:#f3f6fb}.admin-inline{min-width:160px;margin:4px 0 10px}
        .admin-inline input{margin-bottom:5px}.admin-muted{color:#687386;font-size:.9rem}
    </style>
</head>
<body>
<header class="topbar">
    <strong>AR Learning System · Administration</strong>
    <div>Welcome, <c:out value="${user.name}"/> &nbsp; | &nbsp;
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</header>

<main class="admin-wrap">
    <h1>Admin Dashboard</h1>
    <p>Manage student and teacher accounts while preserving learning records.</p>

    <c:if test="${not empty adminMessage}">
        <p class="admin-notice"><c:out value="${adminMessage}"/></p>
    </c:if>

    <section class="admin-card">
        <h2>Create an account</h2>
        <p class="admin-muted">Creates an active student or teacher account. Admin accounts cannot be created here.</p>
        <form method="post" action="${pageContext.request.contextPath}/admin/users">
            <input type="hidden" name="action" value="create">
            <div class="admin-grid">
                <div><label for="new-name">Full name</label><input id="new-name" name="name" maxlength="100" required></div>
                <div><label for="new-email">Email</label><input id="new-email" type="email" name="email" maxlength="150" required></div>
                <div><label for="new-password">Temporary password</label><input id="new-password" type="password" name="password" minlength="6" autocomplete="new-password" required></div>
                <div><label for="new-role">Account type</label>
                    <select id="new-role" name="role" required>
                        <option value="STUDENT">Student</option><option value="TEACHER">Teacher</option>
                    </select>
                </div>
            </div>
            <button class="admin-btn" type="submit">Create account</button>
        </form>
    </section>

    <section class="admin-card">
        <h2>Registered users</h2>
        <form class="admin-search" method="get" action="${pageContext.request.contextPath}/admin/dashboard">
            <input type="search" name="search" placeholder="Search name, email, role or ID" value="<c:out value='${search}'/>">
            <button class="admin-btn" type="submit">Search</button>
            <a class="admin-btn secondary" href="${pageContext.request.contextPath}/admin/dashboard">Clear</a>
        </form>
        <p class="admin-muted">Passwords are never displayed. Deactivated accounts and their learning records remain in the database.</p>

        <div class="admin-table-wrap">
            <table class="admin-table">
                <thead><tr><th>ID</th><th>User</th><th>Role</th><th>Status</th><th>Edit details</th><th>Change password</th><th>Account status</th><th>Delete</th></tr></thead>
                <tbody>
                <c:forEach var="registeredUser" items="${users}">
                    <tr>
                        <td><c:out value="${registeredUser.userId}"/></td>
                        <td><strong><c:out value="${registeredUser.name}"/></strong><br><c:out value="${registeredUser.email}"/></td>
                        <td><c:out value="${registeredUser.role}"/></td>
                        <td><c:out value="${registeredUser.status}"/></td>
                        <td>
                            <form class="admin-inline" method="post" action="${pageContext.request.contextPath}/admin/users">
                                <input type="hidden" name="action" value="edit">
                                <input type="hidden" name="userId" value="<c:out value='${registeredUser.userId}'/>">
                                <label>Name</label><input name="name" maxlength="100" value="<c:out value='${registeredUser.name}'/>" required>
                                <label>Email</label><input type="email" name="email" maxlength="150" value="<c:out value='${registeredUser.email}'/>" required>
                                <button class="admin-btn secondary" type="submit">Save details</button>
                            </form>
                        </td>
                        <td>
                            <form class="admin-inline" method="post" action="${pageContext.request.contextPath}/admin/users">
                                <input type="hidden" name="action" value="password">
                                <input type="hidden" name="userId" value="<c:out value='${registeredUser.userId}'/>">
                                <label>New password</label>
                                <input type="password" name="password" minlength="6" autocomplete="new-password" required>
                                <button class="admin-btn secondary" type="submit">Set password</button>
                            </form>
                        </td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/users">
                                <input type="hidden" name="action" value="status">
                                <input type="hidden" name="userId" value="<c:out value='${registeredUser.userId}'/>">
                                <input type="hidden" name="status" value="${registeredUser.status eq 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}">
                                <button class="admin-btn ${registeredUser.status eq 'ACTIVE' ? 'warning' : ''}" type="submit"
                                    onclick="return confirm('Change this account status?');">
                                    ${registeredUser.status eq 'ACTIVE' ? 'Deactivate' : 'Activate'}
                                </button>
                            </form>
                        </td>
                        <td>
                            <c:if test="${registeredUser.userId ne user.userId}">
                                <form method="post" action="${pageContext.request.contextPath}/admin/users"
                                      onsubmit="return confirm('Permanently delete this account? This will be blocked if linked learning records exist.');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="userId" value="<c:out value='${registeredUser.userId}'/>">
                                    <button class="admin-btn warning" type="submit">Delete user</button>
                                </form>
                            </c:if>
                            <c:if test="${registeredUser.userId eq user.userId}">
                                <span class="admin-muted">Current admin</span>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty users}">
                    <tr><td colspan="8">No users found.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
