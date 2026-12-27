package com.blog.service;

import com.blog.exception.BusinessException;

import com.blog.entity.Blog;
import com.blog.dao.BlogDao;
import com.blog.entity.User;
import com.blog.dao.UserDao;
import com.blog.vo.PageResult;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class BlogService {
    private static final int PAGE_SIZE = 6;
    private final BlogDao blogs = new BlogDao();
    private final UserDao users = new UserDao();

    public List<Blog> list() throws SQLException {
        return blogs.selectAll();
    }

    public PageResult page(String keyword, int userId, int requestedPage) throws SQLException {
        String search = keyword == null ? "" : keyword.trim();
        if (search.length() > 200) throw new BusinessException("搜索关键词过长");
        int total = blogs.countMatching(search, userId);
        int totalPages = Math.max(1, (int) ((total + PAGE_SIZE - 1L) / PAGE_SIZE));
        int page = Math.min(Math.max(1, requestedPage), totalPages);
        return new PageResult(blogs.selectPage(search, userId, PAGE_SIZE, (page - 1) * PAGE_SIZE),
                total, page, totalPages);
    }

    public Blog find(int blogId) throws SQLException {
        return blogs.selectOne(blogId);
    }

    public User author(Blog blog) throws SQLException {
        return users.selectById(blog.getUserId());
    }

    public void publish(User user, String title, String content) throws SQLException {
        blogs.insert(article(user, title, content));
    }

    public boolean edit(User user, int blogId, String title, String content) throws SQLException {
        Blog blog = article(user, title, content);
        blog.setBlogId(blogId);
        return blogs.update(blog);
    }

    private Blog article(User user, String title, String content) {
        if (title == null || title.trim().isEmpty() || title.trim().length() > 200) {
            throw new BusinessException("请输入 1 至 200 字符的标题");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("正文不能为空");
        }
        if (content.getBytes(StandardCharsets.UTF_8).length > 65535) {
            throw new BusinessException("正文过长，请缩短后再提交");
        }
        Blog blog = new Blog();
        blog.setTitle(title.trim());
        blog.setContent(content);
        blog.setUserId(user.getUserId());
        return blog;
    }

    public boolean delete(User user, int blogId) throws SQLException {
        return blogs.delete(blogId, user.getUserId());
    }
}
