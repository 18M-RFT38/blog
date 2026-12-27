package com.blog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.blog.entity.User;
import com.blog.entity.UserProfile;
import com.blog.service.ProfileService;
import com.blog.service.UserService;
import com.blog.vo.UserVO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserService service = new UserService();
    private final ProfileService profiles = new ProfileService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        resp.setHeader("Cache-Control", "no-store");
        resp.setContentType("application/json;charset=UTF-8");
        boolean hasAvatar = false;
        if (user != null) {
            try {
                UserProfile profile = profiles.find(user.getUserId());
                hasAvatar = profile != null && profile.isHasAvatar();
            } catch (SQLException e) {
                getServletContext().log("登录用户头像查询失败", e);
            }
        }
        mapper.writeValue(resp.getWriter(), new UserVO(user == null ? 0 : user.getUserId(),
                user == null ? "" : user.getUsername(), hasAvatar));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            showError(req, resp, "用户名或密码为空");
            return;
        }
        try {
            User user = service.authenticate(username, password);
            if (user == null) {
                showError(req, resp, "用户名或密码错误");
                return;
            }
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute("user", user);
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } catch (SQLException e) {
            getServletContext().log("数据库连接或查询失败", e);
            showError(req, resp, "数据库连接失败，请检查 MySQL 配置");
        }
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.getRequestDispatcher("/blog_login.jsp").forward(req, resp);
    }
}
