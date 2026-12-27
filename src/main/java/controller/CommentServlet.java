package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.User;
import service.BlogService;
import service.CommentService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Collections;

@WebServlet({"/comments", "/deletecomment"})
public class CommentServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();
    private final CommentService service = new CommentService();
    private final BlogService blogs = new BlogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/comments".equals(req.getServletPath())) {
            error(resp, 405, "请使用 POST 请求");
            return;
        }
        if (currentUser(req) == null) {
            error(resp, 401, "请先登录");
            return;
        }
        try {
            int blogId = positiveId(req.getParameter("blogId"));
            if (blogs.find(blogId) == null) {
                error(resp, 404, "文章不存在");
                return;
            }
            json(resp, 200, service.list(blogId));
        } catch (IllegalArgumentException e) {
            error(resp, 400, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("评论查询失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        User user = currentUser(req);
        if (user == null) {
            error(resp, 401, "请先登录");
            return;
        }
        try {
            int blogId = positiveId(req.getParameter("blogId"));
            if ("/deletecomment".equals(req.getServletPath())) {
                int commentId = positiveId(req.getParameter("commentId"));
                if (!service.delete(user, blogId, commentId)) {
                    error(resp, 403, "只能删除自己的评论，或评论已不存在");
                    return;
                }
            } else {
                if (blogs.find(blogId) == null) {
                    error(resp, 404, "文章不存在");
                    return;
                }
                service.publish(user, blogId, req.getParameter("content"));
            }
            json(resp, 200, Collections.singletonMap("success", true));
        } catch (IllegalArgumentException e) {
            error(resp, 400, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            error(resp, 404, "文章已不存在");
        } catch (SQLException e) {
            getServletContext().log("评论操作失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    private User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("user");
    }

    private int positiveId(String value) {
        try {
            int id = Integer.parseInt(value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("编号无效");
    }

    private void error(HttpServletResponse resp, int status, String reason) throws IOException {
        json(resp, status, Collections.singletonMap("reason", reason));
    }

    private void json(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        mapper.writeValue(resp.getWriter(), data);
    }
}
