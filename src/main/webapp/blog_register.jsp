<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    response.setHeader("Cache-Control", "no-store");
    if (session.getAttribute("user") != null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>注册 - 我的博客</title>
    <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<header class="navbar">
    <div class="navbar-inner">
        <a href="index.jsp" class="logo">我的博客</a>
        <div class="nav-links">
            <a href="index.jsp" class="nav-link">首页</a>
            <a href="blog_login.jsp" class="nav-link">登录</a>
        </div>
    </div>
</header>
<main class="login-wrapper" id="main-content">
    <div class="login-container">
        <form action="register" method="post" class="login-dialog">
            <h1>注册账号</h1>
            <div class="row">
                <span><label for="username">用户名</label></span>
                <input type="text" id="username" name="username" maxlength="64" placeholder="请输入用户名" autocomplete="username" required>
            </div>
            <div class="row">
                <span><label for="password">密码</label></span>
                <input type="password" id="password" name="password" minlength="6" maxlength="128" placeholder="至少 6 个字符" autocomplete="new-password" required>
            </div>
            <div class="row">
                <span><label for="confirmation">确认密码</label></span>
                <input type="password" id="confirmation" name="confirmation" minlength="6" maxlength="128" placeholder="再次输入密码" autocomplete="new-password" required>
            </div>
            <% if (request.getAttribute("error") != null) { %>
            <p class="form-error" role="alert"><%= request.getAttribute("error") %></p>
            <% } %>
            <div class="row"><input type="submit" value="注册" id="submit"></div>
            <p class="auth-link">已有账号？<a href="blog_login.jsp">返回登录</a></p>
        </form>
    </div>
</main>
<footer class="footer">© 2026 我的博客</footer>
</body>
</html>
