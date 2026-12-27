<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="WEB-INF/require-login.jspf" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>文章列表 - 我的博客</title><link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<section class="page-banner"><h1>全部文章</h1><p>浏览博客系统中的所有文章</p></section>
<main class="container">
  <div class="right" id="blog-list" aria-live="polite"></div>
</main>
<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>
<script src="js/common.js"></script><script>loadBlogList();</script>
</body>
</html>
