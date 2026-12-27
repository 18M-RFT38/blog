package com.blog.entity;

public class UserProfile {
    private final int userId;
    private final String username;
    private final String bio;
    private final String birthday;
    private final boolean hasAvatar;

    public UserProfile(int userId, String username, String bio, String birthday, boolean hasAvatar) {
        this.userId = userId;
        this.username = username;
        this.bio = bio;
        this.birthday = birthday;
        this.hasAvatar = hasAvatar;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getBio() { return bio; }
    public String getBirthday() { return birthday; }
    public boolean isHasAvatar() { return hasAvatar; }
}
