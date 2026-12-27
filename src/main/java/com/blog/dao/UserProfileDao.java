package com.blog.dao;

import com.blog.entity.UserProfile;
import com.blog.util.DBUtil;

import java.sql.*;

public class UserProfileDao {
    public UserProfile find(int userId) throws SQLException {
        String sql = "select u.userId, u.username, coalesce(p.bio,'') as bio, p.birthday, " +
                "p.avatar is not null as hasAvatar from user u left join user_profile p on u.userId=p.userId " +
                "where u.userId=?";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                Date birthday = result.getDate("birthday");
                return new UserProfile(result.getInt("userId"), result.getString("username"),
                        result.getString("bio"), birthday == null ? "" : birthday.toString(), result.getBoolean("hasAvatar"));
            }
        }
    }

    public byte[] getAvatar(int userId) throws SQLException {
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement("select avatar from user_profile where userId=?")) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBytes("avatar") : null;
            }
        }
    }

    public void save(int userId, String bio, Date birthday, byte[] avatar) throws SQLException {
        String sql = "insert into user_profile(userId,bio,birthday,avatar) values(?,?,?,?) " +
                "on duplicate key update bio=?, birthday=?, avatar=coalesce(?,avatar)";
        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, bio);
            statement.setDate(3, birthday);
            statement.setBytes(4, avatar);
            statement.setString(5, bio);
            statement.setDate(6, birthday);
            statement.setBytes(7, avatar);
            statement.executeUpdate();
        }
    }
}
