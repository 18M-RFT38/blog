<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="WEB-INF/require-login.jspf" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>文章详情 - 我的博客</title>
<link rel="stylesheet" href="editor.md-master/css/editormd.css">
<link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<section class="page-banner"><h1>文章详情</h1><p>阅读博客正文内容</p></section>
<main class="container">
  <article class="blog-content">
    <h3 id="blog-title"></h3>
    <div class="meta-row"><div class="date" id="blog-meta"></div><div class="nav"></div></div>
    <div id="content"></div>
    <p id="detail-status" role="status"></p>
  </article>
</main>
<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>
<script src="js/jquery.min.js"></script>
<script src="editor.md-master/lib/marked.min.js"></script>
<script src="editor.md-master/lib/prettify.min.js"></script>
<script src="editor.md-master/editormd.js"></script>
<script src="js/common.js"></script><script>loadBlogDetail();</script>
</body>
</html>
