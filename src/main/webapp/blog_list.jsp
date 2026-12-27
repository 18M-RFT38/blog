<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="WEB-INF/require-login.jspf" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>文章列表 - 我的博客</title><link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<section class="page-banner"><h1 id="list-heading">全部文章</h1><p id="list-description">浏览博客系统中的所有文章</p></section>
<main class="container">
  <div class="list-header"><h2>文章列表</h2><span class="list-count"></span></div>
  <%@ include file="WEB-INF/blog-search.jspf" %>
  <div class="right" id="blog-list" aria-live="polite"></div>
  <nav class="pagination" id="blog-pagination" aria-label="文章分页"></nav>
</main>
<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>
<script src="js/common.js"></script><script>loadBlogList();</script>
</body>
</html>
