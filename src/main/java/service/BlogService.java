package service;

import model.Blog;
import model.BlogDao;
import model.User;
import model.UserDao;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

public class BlogService {
    private final BlogDao blogs = new BlogDao();
    private final UserDao users = new UserDao();

    public List<Blog> list() throws SQLException {
        return blogs.selectAll();
    }

    public Blog find(int blogId) throws SQLException {
        return blogs.selectOne(blogId);
    }

    public User author(Blog blog) throws SQLException {
        return users.selectById(blog.getUserId());
    }

    public void publish(User user, String title, String content) throws SQLException {
        if (title == null || title.trim().isEmpty() || title.trim().length() > 200) {
            throw new IllegalArgumentException("请输入 1 至 200 字符的标题");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("正文不能为空");
        }
        if (content.getBytes(StandardCharsets.UTF_8).length > 65535) {
            throw new IllegalArgumentException("正文过长，请缩短后再提交");
        }
        Blog blog = new Blog();
        blog.setTitle(title.trim());
        blog.setContent(content);
        blog.setUserId(user.getUserId());
        blogs.insert(blog);
    }

    public boolean delete(User user, int blogId) throws SQLException {
        return blogs.delete(blogId, user.getUserId());
    }
}
