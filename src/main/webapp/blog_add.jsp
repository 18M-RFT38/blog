<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>写博客 - 我的博客</title>
<link rel="stylesheet" href="editor.md-master/css/editormd.css">
<link rel="stylesheet" href="css/blog.css"></head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<main class="add-page" id="main-content">
  <div class="blog-edit-container">
    <h1 class="editor-heading" id="editor-heading">写博客</h1>
    <form id="write-form" method="post" action="addblog">
      <label class="field-label" for="article-title">文章标题</label>
      <div class="title">
        <input type="text" id="article-title" name="title" maxlength="200" required placeholder="在此处输入标题">
        <input type="hidden" name="blogId" id="edit-blog-id" disabled>
        <input type="submit" value="发布文章" id="submit" disabled>
      </div>
      <div id="editor">
        <textarea name="content" aria-label="正文" style="display:none;"></textarea>
      </div>
      <p id="write-status" role="status"></p>
    </form>
  </div>
</main>
<footer class="footer">© 2026 我的博客 · 基于 Servlet + JSP 构建</footer>
<script src="js/jquery.min.js"></script>
<script src="editor.md-master/editormd.js"></script>
<script src="js/common.js"></script><script>bindWriteForm();</script>
</body>
</html>
