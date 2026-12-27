package com.blog.entity;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class Comment {
    private int commentId;
    private int blogId;
    private int userId;
    private String username;
    private boolean hasAvatar;
    private String content;
    private Timestamp postTime;

    public int getCommentId() { return commentId; }
    public void setCommentId(int commentId) { this.commentId = commentId; }
    public int getBlogId() { return blogId; }
    public void setBlogId(int blogId) { this.blogId = blogId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public boolean isHasAvatar() { return hasAvatar; }
    public void setHasAvatar(boolean hasAvatar) { this.hasAvatar = hasAvatar; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getPostTime() { return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(postTime); }
    public void setPostTime(Timestamp postTime) { this.postTime = postTime; }
}
