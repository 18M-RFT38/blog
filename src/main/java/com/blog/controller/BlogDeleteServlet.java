package com.blog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.blog.entity.User;
import com.blog.service.BlogService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;

@WebServlet("/deleteblog")
public class BlogDeleteServlet extends HttpServlet {
    private final BlogService service = new BlogService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        delete(req, resp, false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        delete(req, resp, true);
    }

    private void delete(HttpServletRequest req, HttpServletResponse resp, boolean jsonResponse) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            error(resp, jsonResponse, 401, "当前尚未登录，不能删除");
            return;
        }
        try {
            int blogId = Integer.parseInt(req.getParameter("blogId"));
            if (blogId <= 0) {
                error(resp, jsonResponse, 400, "文章编号无效");
                return;
            }
            if (!service.delete(user, blogId)) {
                error(resp, jsonResponse, 403, "只能删除自己的文章，或文章已不存在");
                return;
            }
            if (jsonResponse) {
                resp.setContentType("application/json;charset=UTF-8");
                mapper.writeValue(resp.getWriter(), Collections.singletonMap("success", true));
            } else {
                resp.sendRedirect(req.getContextPath() + "/index.jsp");
            }
        } catch (NumberFormatException e) {
            error(resp, jsonResponse, 400, "文章编号无效");
        } catch (SQLException e) {
            getServletContext().log("删除博客失败", e);
            error(resp, jsonResponse, 500, "数据库操作失败");
        }
    }

    private void error(HttpServletResponse resp, boolean jsonResponse, int status, String reason) throws IOException {
        resp.setStatus(status);
        if (jsonResponse) {
            resp.setContentType("application/json;charset=UTF-8");
            mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", reason));
        } else {
            resp.setContentType("text/plain;charset=UTF-8");
            resp.getWriter().write(reason);
        }
    }
}
