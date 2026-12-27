<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>我的博客</title><link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<main class="catalogue-layout" id="main-content">
  <aside class="collection-intro">
    <h1>记录思考，<br>分享成长。</h1>
    <p>从课堂记录到生活感悟，在这里阅读、写作和交流。</p>
  </aside>
  <section class="feed-panel" aria-labelledby="feed-heading">
    <div class="list-header"><h2 id="feed-heading">最新文章</h2><span class="list-count" aria-live="polite"></span></div>
    <%@ include file="WEB-INF/blog-search.jspf" %>
    <div class="blog-list" id="blog-list" aria-live="polite"></div>
    <nav class="pagination" id="blog-pagination" aria-label="文章分页"></nav>
  </section>
</main>
<footer class="footer">© 2026 我的博客</footer>
<script src="js/common.js"></script><script>loadBlogList(true);</script>
</body>
</html>
