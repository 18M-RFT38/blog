<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
  <title>个人主页 - 我的博客</title>
  <link rel="stylesheet" href="css/blog.css">
</head>
<body>
<%@ include file="WEB-INF/navbar.jspf" %>
<main class="profile-layout" id="main-content">
  <p id="profile-status" class="state-box" role="status">正在加载个人主页…</p>
  <div id="profile-body" class="profile-columns" hidden>
    <section class="profile-card" aria-labelledby="profile-name">
      <div class="profile-identity">
        <button type="button" class="profile-avatar-button" id="profile-avatar-button" aria-label="查看头像">
          <span id="profile-avatar-slot"></span>
          <span id="avatar-action">查看头像</span>
        </button>
        <div class="profile-info">
          <h1 id="profile-name"></h1>
          <p class="profile-bio" id="profile-bio"></p>
          <dl class="profile-facts"><dt>生日</dt><dd id="profile-birthday"></dd></dl>
        </div>
      </div>
      <form id="profile-form" class="profile-form" method="post" enctype="multipart/form-data" hidden>
        <h2>编辑个人资料</h2>
        <input type="file" name="avatar" id="avatar-input" accept="image/jpeg,image/png,image/gif" hidden>
        <p class="field-hint">点击头像更换图片，支持 JPG、PNG、GIF，最大 3MB。</p>
        <label for="bio">个人简介</label>
        <textarea id="bio" name="bio" rows="4" maxlength="500" placeholder="介绍一下自己"></textarea>
        <label for="birthday">生日</label>
        <input type="date" id="birthday" name="birthday">
        <div class="profile-form-actions">
          <span id="profile-save-status" role="status" aria-live="polite"></span>
          <button type="submit" class="btn btn-primary">保存资料</button>
        </div>
      </form>
    </section>
    <section class="profile-recent" aria-labelledby="recent-heading">
      <div class="list-header"><h2 id="recent-heading">近期文章</h2></div>
      <div id="recent-blogs" class="recent-blogs"></div>
    </section>
  </div>
</main>
<dialog class="avatar-dialog" id="avatar-dialog" aria-labelledby="avatar-dialog-heading">
  <div class="dialog-heading">
    <h2 id="avatar-dialog-heading">头像</h2>
    <button type="button" class="btn btn-read" id="close-avatar-dialog">关闭</button>
  </div>
  <div id="avatar-dialog-image"></div>
</dialog>
<footer class="footer">© 2026 我的博客</footer>
<script src="js/common.js"></script><script src="js/profile.js"></script><script>loadProfilePage();</script>
</body>
</html>
