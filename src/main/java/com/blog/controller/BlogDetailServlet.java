package com.blog.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.blog.entity.Blog;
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
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet({"/blog", "/authorInfo"})
public class BlogDetailServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();
    private final BlogService service = new BlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        boolean authorRequest = "/authorInfo".equals(req.getServletPath());
        String parameter = req.getParameter("blogId");
        HttpSession session = req.getSession(false);
        if ((parameter != null || authorRequest)
                && (session == null || session.getAttribute("user") == null)) {
            error(resp, 401, "请先登录");
            return;
        }
        try {
            if (parameter == null && !authorRequest) {
                mapper.writeValue(resp.getWriter(), service.list());
                return;
            }
            int blogId = Integer.parseInt(parameter);
            if (blogId <= 0) {
                error(resp, 400, "文章编号无效");
                return;
            }
            Blog blog = service.find(blogId);
            if (blog == null) {
                error(resp, 404, "文章不存在");
                return;
            }
            if (authorRequest) {
                User author = service.author(blog);
                if (author == null) {
                    error(resp, 404, "作者不存在");
                    return;
                }
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("userId", author.getUserId());
                result.put("username", author.getUsername());
                mapper.writeValue(resp.getWriter(), result);
            } else {
                mapper.writeValue(resp.getWriter(), blog);
            }
        } catch (NumberFormatException e) {
            error(resp, 400, "文章编号无效");
        } catch (SQLException e) {
            getServletContext().log("博客详情查询失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    private void error(HttpServletResponse resp, int status, String reason) throws IOException {
        resp.setStatus(status);
        mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", reason));
    }
}
