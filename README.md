# Web 博客管理系统

课堂实践工程，使用 Java 17、Tomcat 9、MySQL 8、IDEA、Maven。主要功能如下。

- 登录、注销及 Session 登录状态
- 访客可浏览博客首页、登录后查看文章列表（按时间倒序，显示前 50 个字符）
- 根据博客 ID 查看完整 Markdown 文章和作者
- 使用 Editor.md 编辑、预览和发布 Markdown 文章
- 删除自己的文章，并在服务器校验作者权限
- 编辑自己的文章、标题和正文关键词搜索、文章分页及我的文章筛选
- 用户注册、登录用户发表评论和删除自己的评论
- 个人主页、头像上传与查看、个人简介、生日及近期文章
- 文章列表和详情显示作者头像与用户名，并链接到个人主页

## 项目结构

```text
blog/
├── sql/init.sql
├── pom.xml
└── src/main/
    ├── java/com/blog/
    │   ├── controller/  登录、注册、文章、评论、个人资料及头像 Servlet
    │   ├── dao/         JDBC 数据访问层
    │   ├── entity/      博客、用户、评论和个人资料实体
    │   ├── exception/   业务异常
    │   ├── filter/      字符编码、页面登录检查
    │   ├── service/     业务逻辑层
    │   ├── util/        DBUtil 数据库连接
    │   └── vo/          分页结果、用户信息
    ├── resources/db.properties
    └── webapp/          首页、列表、详情、写作、登录、注册及个人主页 JSP
        ├── css/blog.css
        ├── js/            common.js、jquery.min.js
        ├── editor.md-master/  Markdown 编辑器和渲染资源
        └── WEB-INF/
```
## 运行项目

环境要求：JDK 8 或以上、Tomcat 9、MySQL 8、Maven。项目已在 JDK 17、Tomcat 9.0.123 和 MySQL 8.0.46 环境下验证。

1. 获取完整项目后，进入项目根目录，使用自己的 MySQL 账号登录客户端，然后执行：

   ```sql
   source sql/init.sql
   ```

   或在 MySQL 客户端中直接导入该文件。脚本会创建 `blogsystem`、用户表、个人资料表、博客表、评论表及课堂演示数据。已有数据库可以使用同一脚本补齐新表，已有记录会保留。

2. 在 IDEA 打开本目录并导入 Maven 工程。数据库默认连接 `127.0.0.1:3306/blogsystem`，默认配置位于 `src/main/resources/db.properties`。在 Tomcat 运行配置的环境变量中设置实际的 `BLOG_DB_USER`、`BLOG_DB_PASSWORD`，默认账号为 root、密码为空。需要时可用 `BLOG_DB_URL` 修改连接地址。也支持 Java 系统属性 `blog.db.user`、`blog.db.password`、`blog.db.url` 及 Tomcat 应用级 Environment 配置。专用数据库账号需要 `blogsystem` 的查询、插入和删除权限，以及 `blog` 和 `user_profile` 表的更新权限。

3. 在 IDEA 的 Maven 工具窗口运行 `package`，或在项目根目录执行 `mvn package`（Windows 也可使用 `.\mvnw.cmd package`），生成 `target/blog.war`。使用 Tomcat 9 部署 `blog:war` 或 `blog:war exploded`，上下文设为 `/blog`。访问 http://localhost:8080/blog/（端口根据实际 Tomcat 配置调整）。

4. 演示登录账号为 student / blogdemo2026。另一账号 classmate / blogdemo2026 可验证仅作者能够编辑、删除自己的文章与评论。注册页面支持创建新账号，新账号的密码使用带盐 PBKDF2 哈希保存。

5. 使用 PC 浏览器访问项目。验证流程包含浏览首页、注册并登录、个人资料编辑、头像上传与查看、发布和编辑 Markdown 文章、搜索、分页、查看我的文章、发表评论与删除评论、跨账号权限、删除文章和注销。

## GitHub

本项目使用 Git 和 GitHub 管理版本。创建自己的 GitHub 仓库后，可将对应 URL 设为本项目的 origin。构建产物和本地 IDEA 配置由 `.gitignore` 排除，数据库密码保存在各自的本机部署配置中。

## 验证结果

- 使用 IDEA 自带的 Maven 与默认用户级本地仓库完成标准 `package` 构建。WAR 包含 MySQL Connector/J 8.0.31、Jackson 2.14.3 及所需传递依赖。
- Java 源码按 Java 8 目标版本编译通过，JavaScript 语法检查通过。
- 使用本机 Tomcat 9.0.123、MySQL 8.0.46 和临时测试数据库完成真实 HTTP 与数据库联调。登录、页面访问控制、博客列表及详情、发布、删除、作者查询、跨账号删除权限、中文和多行正文及异常输入测试均通过。
- 已检查 JSP 页面输出、CSS/JavaScript 和 Editor.md 资源可访问。
- 已使用本机正式 MySQL 和 Tomcat 服务部署 Blog，通过浏览器自动化验证访客首页、登录、文章列表、Markdown 实时预览、表单发布、详情渲染、作者权限、删除及注销。
- 扩展功能已通过真实数据库与浏览器验收，覆盖注册校验、密码哈希、编辑保存、关键词搜索、分页、我的文章、评论权限及文章删除时清理关联评论。
- 个人主页和桌面界面已在 1440×900 PC 浏览器中通过真实数据库联调，覆盖头像上传和显示、保存个人简介及生日、文章和评论作者跳转、近期文章、他人头像查看、登录过滤及跨账号资料修改拦截。新的 Java 包结构已通过完整构建及部署验证。
