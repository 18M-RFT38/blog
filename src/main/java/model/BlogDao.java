package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BlogDao {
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

    // 文章列表，正文显示前50个字符
    public List<Blog> selectAll() throws SQLException {
        List<Blog> blogs = new ArrayList<>();
        String sql = "select * from blog order by postTime desc, blogId desc";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Blog blog = readBlog(resultSet);
                String content = blog.getContent();
                if (content.codePointCount(0, content.length()) > 50) {
                    blog.setContent(content.substring(0, content.offsetByCodePoints(0, 50)) + ".....");
                }
                blogs.add(blog);
            }
        }
        return blogs;
    }

    // 博客详情
    public Blog selectOne(int blogId) throws SQLException {
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement("select * from blog where blogId=?")) {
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
        blog.setPostTime(resultSet.getTimestamp("postTime"));
        return blog;
    }
}
