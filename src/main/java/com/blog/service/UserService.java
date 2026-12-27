package com.blog.service;

import com.blog.exception.BusinessException;

import com.blog.entity.User;
import com.blog.dao.UserDao;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Base64;

public class UserService {
    private static final int PASSWORD_ITERATIONS = 120000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserDao users = new UserDao();

    public User authenticate(String username, String password) throws SQLException {
        User user = users.selectByName(username.trim());
        if (user == null || !matchesPassword(password, user.getPassword())) {
            return null;
        }
        user.setPassword("");
        return user;
    }

    public void register(String username, String password, String confirmation) throws SQLException {
        if (username == null || username.trim().isEmpty() || username.trim().length() > 64) {
            throw new BusinessException("请输入 1 至 64 字符的用户名");
        }
        if (password == null || password.length() < 6 || password.length() > 128) {
            throw new BusinessException("密码长度应为 6 至 128 字符");
        }
        if (!password.equals(confirmation)) throw new BusinessException("两次输入的密码不一致");
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword("pbkdf2$" + PASSWORD_ITERATIONS + "$" + encoder.encodeToString(salt) + "$" +
                encoder.encodeToString(derive(password, salt, PASSWORD_ITERATIONS)));
        try {
            users.insert(user);
        } catch (SQLIntegrityConstraintViolationException e) {
            if (e.getErrorCode() == 1062) throw new BusinessException("该用户名已存在");
            throw e;
        }
    }

    private boolean matchesPassword(String password, String stored) {
        // 兼容原课堂 SQL 中已有的演示账号，新注册账号使用带盐哈希。
        if (!stored.startsWith("pbkdf2$")) return stored.equals(password);
        try {
            String[] parts = stored.split("\\$", -1);
            if (parts.length != 4) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 1 || iterations > 1000000) return false;
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(parts[2]);
            byte[] expected = decoder.decode(parts[3]);
            return MessageDigest.isEqual(expected, derive(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("密码处理失败", e);
        } finally {
            spec.clearPassword();
        }
    }
}
