package com.blog.dao;

import com.blog.entity.Blog;
import com.blog.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BlogDao {
    private static final String BLOG_SELECT = "select b.*, u.username, p.avatar is not null as hasAvatar " +
            "from blog b join user u on b.userId=u.userId left join user_profile p on b.userId=p.userId";
    private static final String SEARCH_WHERE = " where (?=0 or b.userId=?) and " +
            "(?='' or b.title like ? escape '!' or b.content like ? escape '!')";

    // 写文章
    public void insert(Blog blog) throws SQLException {
        String sql = "insert into blog(title,content,userId,postTime) values(?,?,?,now())";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, blog.getTitle());
            statement.setString(2, blog.getContent());
            statement.setInt(3, blog.getUserId());
            statement.executeUpdate();
        }
    }

    // 只能删除自己的文章
    public boolean delete(int blogId, int userId) throws SQLException {
        String sql = "delete from blog where blogId=? and userId=?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, blogId);
            statement.setInt(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    // 只能修改自己的文章，发布时间保持原来的值。
    public boolean update(Blog blog) throws SQLException {
        String sql = "update blog set title=?, content=? where blogId=? and userId=?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, blog.getTitle());
            statement.setString(2, blog.getContent());
            statement.setInt(3, blog.getBlogId());
            statement.setInt(4, blog.getUserId());
            return statement.executeUpdate() == 1;
        }
    }

    // 文章列表，正文显示前50个字符
    public List<Blog> selectAll() throws SQLException {
        List<Blog> blogs = new ArrayList<>();
        String sql = BLOG_SELECT + " order by b.postTime desc, b.blogId desc";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                blogs.add(readPreview(resultSet));
            }
        }
        return blogs;
    }

    public int countMatching(String keyword, int userId) throws SQLException {
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement("select count(*) from blog b" + SEARCH_WHERE)) {
            bindSearch(statement, keyword, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    public List<Blog> selectPage(String keyword, int userId, int limit, int offset) throws SQLException {
        List<Blog> blogs = new ArrayList<>();
        String sql = BLOG_SELECT + SEARCH_WHERE + " order by b.postTime desc, b.blogId desc limit ? offset ?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindSearch(statement, keyword, userId);
            statement.setInt(6, limit);
            statement.setInt(7, offset);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) blogs.add(readPreview(result));
            }
        }
        return blogs;
    }

    private void bindSearch(PreparedStatement statement, String keyword, int userId) throws SQLException {
        String escaped = keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        String pattern = "%" + escaped + "%";
        statement.setInt(1, userId);
        statement.setInt(2, userId);
        statement.setString(3, keyword);
        statement.setString(4, pattern);
        statement.setString(5, pattern);
    }

    // 博客详情
    public Blog selectOne(int blogId) throws SQLException {
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(BLOG_SELECT + " where b.blogId=?")) {
            statement.setInt(1, blogId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? readBlog(resultSet) : null;
            }
        }
    }

    private Blog readBlog(ResultSet resultSet) throws SQLException {
        Blog blog = new Blog();
        blog.setBlogId(resultSet.getInt("blogId"));
        blog.setTitle(resultSet.getString("title"));
        blog.setContent(resultSet.getString("content"));
        blog.setUserId(resultSet.getInt("userId"));
        blog.setUsername(resultSet.getString("username"));
        blog.setHasAvatar(resultSet.getBoolean("hasAvatar"));
        blog.setPostTime(resultSet.getTimestamp("postTime"));
        return blog;
    }

    private Blog readPreview(ResultSet resultSet) throws SQLException {
        Blog blog = readBlog(resultSet);
        String content = blog.getContent();
        if (content.codePointCount(0, content.length()) > 50) {
            blog.setContent(content.substring(0, content.offsetByCodePoints(0, 50)) + ".....");
        }
        return blog;
    }
}
