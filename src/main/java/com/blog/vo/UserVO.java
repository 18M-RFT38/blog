package com.blog.vo;

public class UserVO {
    private final int userId;
    private final String username;
    private final boolean hasAvatar;

    public UserVO(int userId, String username, boolean hasAvatar) {
        this.userId = userId;
        this.username = username;
        this.hasAvatar = hasAvatar;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public boolean isHasAvatar() { return hasAvatar; }
}
