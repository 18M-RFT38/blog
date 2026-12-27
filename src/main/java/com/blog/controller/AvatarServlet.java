package com.blog.controller;

import com.blog.service.ProfileService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/avatar")
public class AvatarServlet extends HttpServlet {
    private final ProfileService service = new ProfileService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Cache-Control", "no-store");
        try {
            int userId = Integer.parseInt(req.getParameter("userId"));
            if (userId <= 0) throw new NumberFormatException();
            byte[] avatar = service.avatar(userId);
            if (avatar == null) {
                resp.sendError(404);
                return;
            }
            resp.setHeader("X-Content-Type-Options", "nosniff");
            resp.setContentType("image/png");
            resp.setContentLength(avatar.length);
            resp.getOutputStream().write(avatar);
        } catch (NumberFormatException e) {
            resp.sendError(400);
        } catch (SQLException e) {
            getServletContext().log("头像读取失败", e);
            resp.sendError(500);
        }
    }
}
