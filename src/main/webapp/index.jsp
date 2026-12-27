<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>我的博客</title><link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<section class="hero">
  <h1>记录思考，分享成长</h1>
  <p>一个简单的个人博客系统，支持文章的发布、阅读和交流</p>
</section>
<main class="container">
  <div class="list-header"><h2>最新文章</h2><span class="list-count"></span></div>
  <%@ include file="WEB-INF/blog-search.jspf" %>
  <div class="blog-list" id="blog-list" aria-live="polite"></div>
  <nav class="pagination" id="blog-pagination" aria-label="文章分页"></nav>
</main>
<footer class="footer">@Copyright 2026 我的博客</footer>
<script src="js/common.js"></script><script>loadBlogList(true);</script>
</body>
</html>
