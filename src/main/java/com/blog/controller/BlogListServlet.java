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

@WebServlet("/bloglist")
public class BlogListServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();
    private final BlogService service = new BlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        try {
            String keyword = req.getParameter("keyword");
            String page = req.getParameter("page");
            boolean mine = "true".equals(req.getParameter("mine"));
            if (keyword == null && page == null && !mine) {
                mapper.writeValue(resp.getWriter(), service.list());
                return;
            }
            int userId = 0;
            if (mine) {
                HttpSession session = req.getSession(false);
                User user = session == null ? null : (User) session.getAttribute("user");
                if (user == null) {
                    resp.setStatus(401);
                    mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", "请先登录"));
                    return;
                }
                userId = user.getUserId();
            }
            int pageNumber = page == null ? 1 : Integer.parseInt(page);
            mapper.writeValue(resp.getWriter(), service.page(keyword, userId, pageNumber));
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", "页码无效"));
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
            mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", e.getMessage()));
        } catch (SQLException e) {
            getServletContext().log("博客列表查询失败", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", "文章加载失败"));
        }
    }
}
