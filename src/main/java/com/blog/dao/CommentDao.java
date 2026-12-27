package com.blog.dao;

import com.blog.entity.Comment;
import com.blog.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDao {
    public List<Comment> selectByBlogId(int blogId) throws SQLException {
        List<Comment> comments = new ArrayList<>();
        String sql = "select c.*, u.username, p.avatar is not null as hasAvatar from blog_comment c " +
                "join user u on c.userId=u.userId left join user_profile p on c.userId=p.userId " +
                "where c.blogId=? order by c.postTime, c.commentId";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, blogId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Comment comment = new Comment();
                    comment.setCommentId(result.getInt("commentId"));
                    comment.setBlogId(result.getInt("blogId"));
                    comment.setUserId(result.getInt("userId"));
                    comment.setUsername(result.getString("username"));
                    comment.setHasAvatar(result.getBoolean("hasAvatar"));
                    comment.setContent(result.getString("content"));
                    comment.setPostTime(result.getTimestamp("postTime"));
                    comments.add(comment);
                }
            }
        }
        return comments;
    }

    public void insert(Comment comment) throws SQLException {
        String sql = "insert into blog_comment(blogId,userId,content) values(?,?,?)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, comment.getBlogId());
            statement.setInt(2, comment.getUserId());
            statement.setString(3, comment.getContent());
            statement.executeUpdate();
        }
    }

    public boolean delete(int commentId, int blogId, int userId) throws SQLException {
        String sql = "delete from blog_comment where commentId=? and blogId=? and userId=?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, commentId);
            statement.setInt(2, blogId);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        }
    }
}
