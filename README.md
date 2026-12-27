# Web 博客管理系统

课堂实践工程，使用 Java 17、Tomcat 9、MySQL 8、IDEA、Maven。主要功能如下。

- 登录、注销及 Session 登录状态
- 访客可浏览博客首页、登录后查看文章列表（按时间倒序，显示前 50 个字符）
- 根据博客 ID 查看完整 Markdown 文章和作者
- 使用 Editor.md 编辑、预览和发布 Markdown 文章
- 删除自己的文章，并在服务器校验作者权限

## 项目结构

```text
blog/
├── blog.sql
├── pom.xml
└── src/main/
    ├── java/
    │   ├── model/       Blog、BlogDao、User、UserDao、DBUtil
    │   ├── service/     BlogService、UserService
    │   └── controller/  LoginServlet、LogoutServlet、BlogListServlet、BlogDetailServlet、BlogAddServlet、BlogDeleteServlet
    └── webapp/          首页、列表、详情、写文章与登录 JSP
        ├── css/blog.css
        ├── js/            common.js、jquery.min.js
        ├── editor.md-master/  Markdown 编辑器和渲染资源
        └── WEB-INF/
```

使用课堂方案的 Servlet、JDBC、MySQL、JSP、CSS 和异步 JSON 请求。Controller 负责处理 HTTP 请求和响应，Service 处理业务校验，DAO 负责数据库读写。common.js 使用浏览器自带的 fetch，Markdown 编辑与详情渲染使用资料 P 提供的 Editor.md 及其本地依赖。

## 运行项目

环境要求：JDK 8 或以上、Tomcat 9、MySQL 8、Maven。项目已在 JDK 17、Tomcat 9.0.123 和 MySQL 8.0.46 环境下验证。

1. 获取完整项目后，进入包含 `blog.sql` 的项目根目录，使用自己的 MySQL 账号登录客户端，然后执行：

   ```sql
   source blog.sql
   ```

   或在 MySQL 客户端中直接导入该文件。脚本会创建 `blogsystem`、两张数据库表及课堂演示数据。

2. 在 IDEA 打开本目录并导入 Maven 工程。数据库默认连接 `127.0.0.1:3306/blogsystem`。在 Tomcat 运行配置的环境变量中设置实际的 `BLOG_DB_USER`、`BLOG_DB_PASSWORD`，默认账号为 root、密码为空。需要时可用 `BLOG_DB_URL` 修改连接地址。也支持 Java 系统属性 `blog.db.user`、`blog.db.password`、`blog.db.url` 及 Tomcat 应用级 Environment 配置。

3. 在 IDEA 的 Maven 工具窗口运行 `package`，或在项目根目录执行 `mvn package`（Windows 也可使用 `.\mvnw.cmd package`），生成 `target/blog.war`。使用 Tomcat 9 部署 `blog:war` 或 `blog:war exploded`，上下文设为 `/blog`。访问 http://localhost:8080/blog/（端口根据实际 Tomcat 配置调整）。

4. 演示登录账号：student / blogdemo2026。另一账号 classmate / blogdemo2026 可验证只能删除自己的文章。这些是本地课堂演示账号；非生产认证方案。

5. 验证流程：访客浏览首页、登录、查看文章列表、进入详情、使用 Markdown 编辑器写文章并发布、刷新确认保留、删除自己的文章、使用另一账号检查删除权限、注销。

## GitHub

本项目使用 Git 和 GitHub 管理版本。创建自己的 GitHub 仓库后，可将对应 URL 设为本项目的 origin。构建产物和本地 IDEA 配置由 `.gitignore` 排除，数据库密码保存在各自的本机部署配置中。

## 验证结果

- Maven Central 依赖下载成功，已使用 IDEA 自带的 Maven 与默认用户级本地仓库完成标准 `package` 构建。WAR 包含 MySQL Connector/J 8.0.31、Jackson 2.14.3 及所需传递依赖。
- Java 源码按 Java 8 目标版本编译通过，JavaScript 语法检查通过。
- 使用本机 Tomcat 9.0.123、MySQL 8.0.46 和临时测试数据库完成真实 HTTP 与数据库联调。登录、页面访问控制、博客列表及详情、发布、删除、作者查询、跨账号删除权限、中文和多行正文及异常输入测试均通过。
- 已检查 JSP 页面输出、CSS/JavaScript 和 Editor.md 资源可访问。
- 已使用本机正式 MySQL 和 Tomcat 服务部署 Blog，通过浏览器自动化验证访客首页、登录、文章列表、Markdown 实时预览、表单发布、详情渲染、作者权限、删除及注销。
