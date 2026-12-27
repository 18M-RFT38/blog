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
    <title>登录</title>
    <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<header class="navbar">
    <div class="navbar-inner">
        <a href="index.jsp" class="logo">我的博客</a>
        <div class="nav-links">
            <a href="index.jsp" class="nav-link">首页</a>
            <a href="blog_list.jsp" class="nav-link">文章列表</a>
        </div>
    </div>
</header>
<main class="login-wrapper" id="main-content">
    <div class="login-container">
        <form action="login" method="post">
            <div class="login-dialog">
                <h1>登录</h1>
                <div class="row">
                    <span><label for="username">用户名</label></span>
                    <input type="text" id="username" name="username" placeholder="请输入用户名" autocomplete="username" required>
                </div>
                <div class="row">
                    <span><label for="password">密码</label></span>
                    <input type="password" id="password" name="password" placeholder="请输入密码" autocomplete="current-password" required>
                </div>
                <% if (request.getAttribute("error") != null) { %>
                <p role="alert" style="color:#dc2626;margin-bottom:16px"><%= request.getAttribute("error") %></p>
                <% } %>
                <% if ("1".equals(request.getParameter("registered"))) { %>
                <p class="form-success" role="status">注册成功，请登录。</p>
                <% } %>
                <div class="row"><input type="submit" id="submit" value="登录"></div>
                <p class="auth-link">还没有账号？<a href="blog_register.jsp">注册账号</a></p>
            </div>
        </form>
    </div>
</main>
<footer class="footer">© 2026 我的博客</footer>
</body>
</html>
