package com.blog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.blog.entity.User;
import com.blog.entity.UserProfile;
import com.blog.service.ProfileService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/profile")
@MultipartConfig(maxFileSize = 3 * 1024 * 1024L, maxRequestSize = 4 * 1024 * 1024L)
public class ProfileServlet extends HttpServlet {
    private final ProfileService service = new ProfileService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User user = currentUser(req);
            String parameter = req.getParameter("userId");
            if (parameter == null && user == null) {
                error(resp, 401, "请先登录");
                return;
            }
            int userId = parameter == null ? user.getUserId() : Integer.parseInt(parameter);
            if (userId <= 0) throw new NumberFormatException();
            UserProfile profile = service.find(userId);
            if (profile == null) {
                error(resp, 404, "用户不存在");
                return;
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("profile", profile);
            result.put("recentBlogs", service.recentBlogs(userId));
            json(resp, 200, result);
        } catch (NumberFormatException e) {
            error(resp, 400, "用户编号无效");
        } catch (SQLException e) {
            getServletContext().log("个人主页查询失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = currentUser(req);
        if (user == null) {
            error(resp, 401, "请先登录");
            return;
        }
        try {
            String targetId = req.getParameter("userId");
            if (targetId != null && !targetId.equals(String.valueOf(user.getUserId()))) {
                error(resp, 403, "只能修改自己的个人资料");
                return;
            }
            Part avatar = req.getPart("avatar");
            try (InputStream image = avatar == null || avatar.getSize() == 0 ? null : avatar.getInputStream()) {
                service.save(user.getUserId(), req.getParameter("bio"), req.getParameter("birthday"), image);
            }
            json(resp, 200, Collections.singletonMap("success", true));
        } catch (IllegalStateException e) {
            error(resp, 413, "头像图片不能超过3MB");
        } catch (IllegalArgumentException | ServletException e) {
            error(resp, 400, e instanceof IllegalArgumentException ? e.getMessage() : "请上传有效的图片");
        } catch (SQLException e) {
            getServletContext().log("个人资料保存失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    private void json(HttpServletResponse resp, int status, Object value) throws IOException {
        resp.setStatus(status);
        resp.setHeader("Cache-Control", "no-store");
        resp.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(resp.getWriter(), value);
    }

    private void error(HttpServletResponse resp, int status, String reason) throws IOException {
        json(resp, status, Collections.singletonMap("reason", reason));
    }
}
