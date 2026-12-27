// 公共逻辑：通过 GET /login 获取当前登录状态，使用异步请求加载文章。
async function requestJson(url, options) {
    const response = await fetch(url, {cache: "no-store", ...options});
    if (response.status === 401) {
        location.assign("blog_login.jsp");
        throw new Error("请先登录");
    }
    if (!(response.headers.get("Content-Type") || "").includes("application/json")) {
        throw new Error("服务器响应异常，请稍后重试");
    }
    const result = await response.json();
    if (!response.ok) throw new Error(result.reason || "请求失败");
    return result;
}

async function getUserInfo(requireLogin = true) {
    const user = await requestJson("login");
    const area = document.getElementById("userArea");
    const writeBtn = document.getElementById("writeBtn");
    if (user.userId) {
        const card = element("div", "card");
        card.appendChild(element("h3", "", user.username));
        const logout = element("a", "nav-link", "退出登录");
        logout.href = "logout";
        area.replaceChildren(card, logout);
        writeBtn.href = "blog_add.jsp";
    } else {
        const login = element("a", "nav-link", "登录");
        login.href = "blog_login.jsp";
        area.replaceChildren(login);
        writeBtn.href = "blog_login.jsp";
    }
    if (requireLogin && !user.userId) {
        location.assign("blog_login.jsp");
        throw new Error("请先登录");
    }
    return user;
}

function element(tag, className, content) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (content !== undefined) node.textContent = content;
    return node;
}

function deleteButton(blog, reportError) {
    const button = element("button", "btn btn-delete", "删除");
    button.type = "button";
    button.addEventListener("click", async function () {
        if (!confirm("确定删除《" + blog.title + "》吗？")) return;
        button.disabled = true;
        try {
            await requestJson("deleteblog", {
                method: "POST",
                body: new URLSearchParams({blogId: blog.blogId})
            });
            location.assign("index.jsp");
        } catch (error) {
            reportError(error.message);
            button.disabled = false;
        }
    });
    return button;
}

async function loadBlogList(home = false) {
    const list = document.getElementById("blog-list");
    list.replaceChildren(element("div", "state-box", "正在加载文章…"));
    try {
        const user = await getUserInfo(!home);
        const blogs = await requestJson("bloglist");
        const count = document.querySelector(".list-count");
        if (count) count.textContent = "共 " + blogs.length + " 篇";
        list.replaceChildren();
        if (blogs.length === 0) {
            const empty = element("div", "state-box", "还没有文章，");
            const link = element("a", "", user.userId ? "写第一篇文章" : "登录后发布文章");
            link.href = user.userId ? "blog_add.jsp" : "blog_login.jsp";
            empty.appendChild(link);
            list.appendChild(empty);
            return;
        }
        for (const blog of blogs) {
            const card = element("article", home ? "blog-card" : "blog");
            const title = element("h3", home ? "blog-title" : "title", blog.title);
            const dateText = home ? blog.postTime + " · 文章编号 #" + blog.blogId : blog.postTime;
            const date = element("p", home ? "blog-meta" : "date", dateText);
            const content = element("p", home ? "blog-desc" : "desc", blog.content);
            const link = element("a", home ? "btn btn-read" : "", home ? "阅读全文" : "查看全文 >>");
            link.href = "blog_detail.jsp?blogId=" + encodeURIComponent(blog.blogId);
            card.append(title, date, content);
            if (home) {
                const actions = element("div", "blog-actions");
                actions.appendChild(link);
                if (user.userId === blog.userId) {
                    actions.appendChild(deleteButton(blog, message => alert(message)));
                }
                card.appendChild(actions);
            } else {
                card.appendChild(link);
            }
            list.appendChild(card);
        }
    } catch (error) {
        list.replaceChildren(element("div", "state-box", error.message));
    }
}

async function loadBlogDetail() {
    const status = document.getElementById("detail-status");
    status.textContent = "正在加载文章…";
    try {
        const user = await getUserInfo();
        const id = new URLSearchParams(location.search).get("blogId");
        if (!id) throw new Error("文章编号无效");
        const params = "?blogId=" + encodeURIComponent(id);
        const blog = await requestJson("blog" + params);
        const author = await requestJson("authorInfo" + params);
        document.getElementById("blog-title").textContent = blog.title;
        document.getElementById("blog-meta").textContent = blog.postTime + "　作者：" + author.username;
        editormd.markdownToHTML("content", {
            markdown: blog.content || "",
            htmlDecode: false
        });
        status.textContent = "";
        // 只有作者本人显示删除按钮，服务器还会再次检查权限。
        if (author.userId === user.userId) {
            document.querySelector(".nav").appendChild(deleteButton(blog, message => {
                status.textContent = message;
            }));
        }
    } catch (error) {
        status.textContent = error.message;
    }
}

async function bindWriteForm() {
    const form = document.getElementById("write-form");
    const status = document.getElementById("write-status");
    const button = form.querySelector("input[type=submit]");
    try {
        await getUserInfo();
    } catch (error) {
        status.textContent = error.message;
        return;
    }
    status.textContent = "正在加载编辑器…";
    const editor = editormd("editor", {
        width: "100%",
        height: "calc(100vh - 280px)",
        markdown: "# 在这里写下一篇博客",
        path: "editor.md-master/lib/",
        saveHTMLToTextarea: true,
        htmlDecode: false,
        onload: function () {
            status.textContent = "";
            button.disabled = false;
        }
    });
    form.addEventListener("submit", function (event) {
        if (button.disabled) {
            event.preventDefault();
            return;
        }
        const markdown = editor.getMarkdown();
        if (!markdown.trim()) {
            event.preventDefault();
            status.textContent = "正文不能为空";
            return;
        }
        form.elements.content.value = markdown;
        button.disabled = true;
    });
}
