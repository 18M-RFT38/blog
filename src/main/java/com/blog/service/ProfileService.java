package com.blog.service;

import com.blog.exception.BusinessException;

import com.blog.entity.Blog;
import com.blog.dao.BlogDao;
import com.blog.entity.UserProfile;
import com.blog.dao.UserProfileDao;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Iterator;
import java.util.List;

public class ProfileService {
    private final UserProfileDao profiles = new UserProfileDao();
    private final BlogDao blogs = new BlogDao();

    public UserProfile find(int userId) throws SQLException {
        return profiles.find(userId);
    }

    public List<Blog> recentBlogs(int userId) throws SQLException {
        return blogs.selectPage("", userId, 5, 0);
    }

    public byte[] avatar(int userId) throws SQLException {
        return profiles.getAvatar(userId);
    }

    public void save(int userId, String bio, String birthday, InputStream image) throws SQLException {
        String introduction = bio == null ? "" : bio.trim();
        if (introduction.length() > 500) throw new BusinessException("个人简介不能超过500字符");
        Date birthDate = null;
        if (birthday != null && !birthday.isEmpty()) {
            try {
                LocalDate date = LocalDate.parse(birthday);
                if (date.getYear() < 1000 || date.isAfter(LocalDate.now(ZoneId.of("Asia/Shanghai")))) {
                    throw new BusinessException("请选择有效的生日");
                }
                birthDate = Date.valueOf(date);
            } catch (DateTimeParseException e) {
                throw new BusinessException("请选择有效的生日");
            }
        }
        profiles.save(userId, introduction, birthDate, image == null ? null : normalizeAvatar(image));
    }

    private byte[] normalizeAvatar(InputStream input) {
        try (ImageInputStream stream = new MemoryCacheImageInputStream(input)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new BusinessException("请选择有效的 JPG、PNG 或 GIF 图片");
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!"JPEG".equalsIgnoreCase(format) && !"PNG".equalsIgnoreCase(format) && !"GIF".equalsIgnoreCase(format)) {
                    throw new BusinessException("请选择 JPG、PNG 或 GIF 图片");
                }
                reader.setInput(stream, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > 8192 || height > 8192 || (long) width * height > 32000000) {
                    throw new BusinessException("图片尺寸过大，请缩小后重试");
                }
                int subsample = Math.max(1, Math.max(width, height) / 1024);
                ImageReadParam param = reader.getDefaultReadParam();
                param.setSourceSubsampling(subsample, subsample, 0, 0);
                BufferedImage source = reader.read(0, param);
                double scale = Math.min(1.0, 768.0 / Math.max(source.getWidth(), source.getHeight()));
                BufferedImage avatar = new BufferedImage(Math.max(1, (int) Math.round(source.getWidth() * scale)),
                        Math.max(1, (int) Math.round(source.getHeight() * scale)), BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = avatar.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    graphics.drawImage(source, 0, 0, avatar.getWidth(), avatar.getHeight(), null);
                } finally {
                    graphics.dispose();
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                if (!ImageIO.write(avatar, "png", output)) throw new IOException("PNG encoder unavailable");
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new BusinessException("无法读取图片，请选择有效的图片文件", e);
        }
    }
}
