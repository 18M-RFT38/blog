package controller;

import model.User;
import service.BlogService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/addblog")
public class BlogAddServlet extends HttpServlet {
    private final BlogService service = new BlogService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            error(resp, 401, "当前用户未登录，不能提交博客");
            return;
        }
        try {
            service.publish(user, req.getParameter("title"), req.getParameter("content"));
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } catch (IllegalArgumentException e) {
            error(resp, 400, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("发布博客失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    private void error(HttpServletResponse resp, int status, String reason) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().write(reason);
    }
}
