async function loadProfilePage() {
    const pageStatus = document.getElementById("profile-status");
    const body = document.getElementById("profile-body");
    const form = document.getElementById("profile-form");
    const avatarButton = document.getElementById("profile-avatar-button");
    const avatarSlot = document.getElementById("profile-avatar-slot");
    const avatarAction = document.getElementById("avatar-action");
    const avatarInput = document.getElementById("avatar-input");
    const saveStatus = document.getElementById("profile-save-status");
    const dialog = document.getElementById("avatar-dialog");
    const dialogImage = document.getElementById("avatar-dialog-image");
    const recent = document.getElementById("recent-blogs");
    let previewUrl = null;
    let profile;
    let isOwn = false;

    function renderProfile(result) {
        profile = result.profile;
        document.title = profile.username + "的个人主页 - 我的博客";
        document.getElementById("profile-name").textContent = profile.username;
        document.getElementById("profile-bio").textContent = profile.bio || "暂无个人简介";
        document.getElementById("profile-birthday").textContent = profile.birthday || "暂未设置";
        avatarSlot.replaceChildren(avatarNode(profile, "avatar-large"));
        avatarAction.textContent = isOwn ? "更换头像" : "查看头像";
        avatarButton.setAttribute("aria-label", avatarAction.textContent);
        form.hidden = !isOwn;
        if (isOwn) {
            form.elements.bio.value = profile.bio;
            form.elements.birthday.value = profile.birthday;
        }
        recent.replaceChildren();
        if (result.recentBlogs.length === 0) {
            recent.appendChild(element("p", "empty-message", "还没有发布文章"));
        }
        for (const blog of result.recentBlogs) {
            const row = element("a", "recent-blog");
            row.href = "blog_detail.jsp?blogId=" + encodeURIComponent(blog.blogId);
            row.append(element("strong", "recent-title", blog.title), element("time", "article-date", blog.postTime.slice(0, 10)));
            recent.appendChild(row);
        }
    }

    try {
        const user = await getUserInfo(false);
        const requestedId = new URLSearchParams(location.search).get("userId");
        if (requestedId === null && !user.userId) {
            location.assign("blog_login.jsp");
            return;
        }
        const id = requestedId === null ? user.userId : requestedId;
        const result = await requestJson("profile?userId=" + encodeURIComponent(id));
        isOwn = user.userId === result.profile.userId;
        renderProfile(result);
        form.elements.birthday.max = new Date(Date.now() + 8 * 60 * 60 * 1000).toISOString().slice(0, 10);
        pageStatus.hidden = true;
        body.hidden = false;
    } catch (error) {
        pageStatus.textContent = error.message;
        return;
    }

    avatarButton.addEventListener("click", () => {
        if (isOwn) {
            avatarInput.click();
            return;
        }
        document.getElementById("avatar-dialog-heading").textContent = profile.username + "的头像";
        dialogImage.replaceChildren();
        if (profile.hasAvatar) {
            const image = element("img", "avatar-full");
            image.src = "avatar?userId=" + encodeURIComponent(profile.userId);
            image.alt = profile.username + "的头像";
            dialogImage.appendChild(image);
        } else {
            dialogImage.appendChild(avatarNode(profile, "avatar-large"));
        }
        dialog.showModal();
    });
    document.getElementById("close-avatar-dialog").addEventListener("click", () => dialog.close());
    dialog.addEventListener("click", event => {
        if (event.target === dialog) dialog.close();
    });

    avatarInput.addEventListener("change", () => {
        const image = avatarInput.files[0];
        if (!image) return;
        if (previewUrl) URL.revokeObjectURL(previewUrl);
        previewUrl = null;
        if (image.size > 3 * 1024 * 1024 || (image.type && !["image/jpeg", "image/png", "image/gif"].includes(image.type))) {
            avatarInput.value = "";
            avatarSlot.replaceChildren(avatarNode(profile, "avatar-large"));
            saveStatus.textContent = "请选择不超过3MB的 JPG、PNG 或 GIF 图片";
            return;
        }
        previewUrl = URL.createObjectURL(image);
        avatarSlot.replaceChildren(avatarNode(profile, "avatar-large", previewUrl));
        saveStatus.textContent = "头像已选择，保存后生效";
    });

    form.addEventListener("submit", async event => {
        event.preventDefault();
        const submit = form.querySelector("button[type=submit]");
        if (submit.disabled) return;
        submit.disabled = true;
        saveStatus.textContent = "正在保存…";
        try {
            await requestJson("profile", {method: "POST", body: new FormData(form)});
            if (previewUrl) URL.revokeObjectURL(previewUrl);
            previewUrl = null;
            avatarInput.value = "";
            renderProfile(await requestJson("profile?userId=" + encodeURIComponent(profile.userId)));
            await getUserInfo(false);
            saveStatus.textContent = "个人资料已保存";
        } catch (error) {
            saveStatus.textContent = error.message;
        } finally {
            submit.disabled = false;
        }
    });
}
