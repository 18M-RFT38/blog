package com.blog.service;

import com.blog.exception.BusinessException;

import com.blog.entity.Comment;
import com.blog.dao.CommentDao;
import com.blog.entity.User;

import java.sql.SQLException;
import java.util.List;

public class CommentService {
    private final CommentDao comments = new CommentDao();

    public List<Comment> list(int blogId) throws SQLException {
        return comments.selectByBlogId(blogId);
    }

    public void publish(User user, int blogId, String content) throws SQLException {
        if (content == null || content.trim().isEmpty() || content.length() > 500) {
            throw new BusinessException("请输入 1 至 500 字符的评论");
        }
        Comment comment = new Comment();
        comment.setBlogId(blogId);
        comment.setUserId(user.getUserId());
        comment.setContent(content.trim());
        comments.insert(comment);
    }

    public boolean delete(User user, int blogId, int commentId) throws SQLException {
        return comments.delete(commentId, blogId, user.getUserId());
    }
}
