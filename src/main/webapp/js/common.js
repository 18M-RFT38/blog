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
    const myBlogsBtn = document.getElementById("myBlogsBtn");
    myBlogsBtn.hidden = !user.userId;
    if (user.userId) {
        const card = authorLink(user, "nav-author");
        const logout = element("a", "nav-link", "退出登录");
        logout.href = "logout";
        area.replaceChildren(card, logout);
        writeBtn.href = "blog_add.jsp";
    } else {
        const login = element("a", "nav-link", "登录");
        login.href = "blog_login.jsp";
        const register = element("a", "nav-link", "注册");
        register.href = "blog_register.jsp";
        area.replaceChildren(login, register);
        writeBtn.href = "blog_login.jsp";
    }
    if (requireLogin && !user.userId) {
        location.assign("blog_login.jsp");
        throw new Error("请先登录");
    }
    const page = location.pathname.split("/").pop() || "index.jsp";
    const mine = new URLSearchParams(location.search).get("mine") === "true";
    for (const link of document.querySelectorAll(".nav-links a")) {
        const href = link.getAttribute("href");
        if (href === page && !mine || mine && href === "blog_list.jsp?mine=true") {
            link.setAttribute("aria-current", "page");
        }
    }
    return user;
}

function element(tag, className, content) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (content !== undefined) node.textContent = content;
    return node;
}

function avatarNode(user, size = "", previewUrl = null) {
    const avatar = element("span", "avatar" + (size ? " " + size : ""));
    avatar.setAttribute("aria-hidden", "true");
    const initial = Array.from(user.username || "?")[0].toLocaleUpperCase();
    avatar.textContent = initial;
    if (previewUrl || user.hasAvatar) {
        const image = element("img", "");
        image.alt = "";
        image.loading = "lazy";
        image.src = previewUrl || "avatar?userId=" + encodeURIComponent(user.userId);
        image.addEventListener("error", () => { avatar.textContent = initial; });
        avatar.replaceChildren(image);
    }
    return avatar;
}

function authorLink(user, extraClass = "") {
    const link = element("a", "author-link" + (extraClass ? " " + extraClass : ""));
    link.href = "profile.jsp?userId=" + encodeURIComponent(user.userId);
    link.setAttribute("aria-label", "查看 " + user.username + " 的个人主页");
    link.append(avatarNode(user), element("span", "author-name", user.username));
    return link;
}

function articleMeta(blog) {
    const meta = element("div", "article-meta");
    meta.append(authorLink(blog), element("time", "article-date", blog.postTime));
    return meta;
}

function deleteButton(blog, reportError, destination = "index.jsp") {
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
            location.assign(destination);
        } catch (error) {
            reportError(error.message);
            button.disabled = false;
        }
    });
    return button;
}

function editLink(blog) {
    const link = element("a", "btn btn-edit", "编辑");
    link.href = "blog_add.jsp?blogId=" + encodeURIComponent(blog.blogId);
    return link;
}

function renderPagination(page, keyword, mine) {
    const nav = document.getElementById("blog-pagination");
    nav.replaceChildren();
    function pageLink(label, target) {
        if (target < 1 || target > page.totalPages) {
            const disabled = element("span", "btn page-disabled", label);
            disabled.setAttribute("aria-disabled", "true");
            return disabled;
        }
        const query = new URLSearchParams({page: target});
        if (keyword) query.set("keyword", keyword);
        if (mine) query.set("mine", "true");
        const link = element("a", "btn btn-read", label);
        link.href = "?" + query;
        return link;
    }
    nav.append(pageLink("上一页", page.page - 1),
        element("span", "page-indicator", "第 " + page.page + " / " + page.totalPages + " 页"),
        pageLink("下一页", page.page + 1));
}

async function loadBlogList(home = false) {
    const list = document.getElementById("blog-list");
    list.replaceChildren(element("div", "state-box", "正在加载文章…"));
    try {
        const user = await getUserInfo(!home);
        const params = new URLSearchParams(location.search);
        const keyword = params.get("keyword") || "";
        const mine = !home && params.get("mine") === "true";
        document.getElementById("search-input").value = keyword;
        document.getElementById("mine-input").disabled = !mine;
        if (mine) {
            document.getElementById("list-heading").textContent = "我的文章";
            document.getElementById("list-description").textContent = "查看和管理自己发布的博客";
        }
        const query = new URLSearchParams({page: params.get("page") || "1", keyword});
        if (mine) query.set("mine", "true");
        const page = await requestJson("bloglist?" + query);
        const blogs = page.blogs;
        const count = document.querySelector(".list-count");
        if (count) count.textContent = "共 " + page.total + " 篇";
        renderPagination(page, keyword, mine);
        list.replaceChildren();
        if (blogs.length === 0) {
            if (keyword) {
                list.appendChild(element("div", "state-box", "没有找到符合条件的文章"));
                return;
            }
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
            const content = element("p", home ? "blog-desc" : "desc", blog.content);
            const link = element("a", "btn btn-read", home ? "阅读全文" : "查看全文");
            link.href = "blog_detail.jsp?blogId=" + encodeURIComponent(blog.blogId);
            card.append(articleMeta(blog), title, content);
            if (home || mine) {
                const actions = element("div", "blog-actions");
                actions.appendChild(link);
                if (user.userId === blog.userId) {
                    actions.append(editLink(blog), deleteButton(blog, message => alert(message), location.pathname + location.search));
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
        document.getElementById("blog-meta").replaceChildren(authorLink({
            userId: author.userId, username: author.username, hasAvatar: blog.hasAvatar
        }), element("time", "article-date", blog.postTime));
        editormd.markdownToHTML("content", {
            markdown: blog.content || "",
            htmlDecode: false
        });
        status.textContent = "";
        // 只有作者本人显示删除按钮，服务器还会再次检查权限。
        if (author.userId === user.userId) {
            document.querySelector(".nav").append(editLink(blog), deleteButton(blog, message => {
                status.textContent = message;
            }));
        }
        await bindComments(blog, user);
    } catch (error) {
        status.textContent = error.message;
    }
}

async function bindComments(blog, user) {
    const section = document.getElementById("comment-section");
    const form = document.getElementById("comment-form");
    const list = document.getElementById("comment-list");
    const input = document.getElementById("comment-content");
    const status = document.getElementById("comment-status");
    const submit = form.querySelector("button[type=submit]");
    section.hidden = false;

    async function refreshComments() {
        const comments = await requestJson("comments?blogId=" + encodeURIComponent(blog.blogId));
        list.replaceChildren();
        if (comments.length === 0) {
            list.appendChild(element("p", "comment-empty", "还没有评论，欢迎发表你的想法。"));
            return;
        }
        for (const comment of comments) {
            const item = element("article", "comment-item");
            const header = element("div", "comment-header");
            header.append(authorLink(comment, "comment-author"), element("span", "comment-time", comment.postTime));
            if (comment.userId === user.userId) {
                const button = element("button", "btn btn-delete", "删除评论");
                button.type = "button";
                button.addEventListener("click", async () => {
                    if (!confirm("确定删除这条评论吗？")) return;
                    button.disabled = true;
                    try {
                        await requestJson("deletecomment", {
                            method: "POST",
                            body: new URLSearchParams({blogId: blog.blogId, commentId: comment.commentId})
                        });
                        await refreshComments();
                    } catch (error) {
                        status.textContent = error.message;
                        button.disabled = false;
                    }
                });
                header.appendChild(button);
            }
            item.append(header, element("p", "comment-content", comment.content));
            list.appendChild(item);
        }
    }

    form.addEventListener("submit", async event => {
        event.preventDefault();
        if (submit.disabled) return;
        submit.disabled = true;
        status.textContent = "";
        try {
            await requestJson("comments", {
                method: "POST",
                body: new URLSearchParams({blogId: blog.blogId, content: input.value})
            });
            input.value = "";
            await refreshComments();
            status.textContent = "评论已发表";
        } catch (error) {
            status.textContent = error.message;
        } finally {
            submit.disabled = false;
        }
    });
    try {
        await refreshComments();
    } catch (error) {
        status.textContent = error.message;
    }
}

async function bindWriteForm() {
    const form = document.getElementById("write-form");
    const status = document.getElementById("write-status");
    const button = form.querySelector("input[type=submit]");
    let initialMarkdown = "# 在这里写下一篇博客";
    try {
        const user = await getUserInfo();
        const id = new URLSearchParams(location.search).get("blogId");
        if (id !== null) {
            const blog = await requestJson("blog?blogId=" + encodeURIComponent(id));
            if (blog.userId !== user.userId) throw new Error("只能修改自己的文章");
            form.action = "editblog";
            form.elements.title.value = blog.title;
            form.elements.blogId.value = blog.blogId;
            form.elements.blogId.disabled = false;
            initialMarkdown = blog.content;
            document.getElementById("editor-heading").textContent = "编辑博客";
            document.title = "编辑博客 - 我的博客";
            button.value = "保存修改";
        }
    } catch (error) {
        status.textContent = error.message;
        return;
    }
    status.textContent = "正在加载编辑器…";
    const editor = editormd("editor", {
        width: "100%",
        height: "calc(100vh - 280px)",
        markdown: initialMarkdown,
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
