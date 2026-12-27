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

@WebServlet("/editblog")
public class BlogEditServlet extends HttpServlet {
    private final BlogService service = new BlogService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            error(resp, 401, "请先登录");
            return;
        }
        try {
            int blogId = Integer.parseInt(req.getParameter("blogId"));
            if (blogId <= 0) throw new IllegalArgumentException("文章编号无效");
            if (!service.edit(user, blogId, req.getParameter("title"), req.getParameter("content"))) {
                error(resp, 403, "只能修改自己的文章，或文章已不存在");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/blog_detail.jsp?blogId=" + blogId);
        } catch (NumberFormatException e) {
            error(resp, 400, "文章编号无效");
        } catch (IllegalArgumentException e) {
            error(resp, 400, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("修改博客失败", e);
            error(resp, 500, "数据库操作失败");
        }
    }

    private void error(HttpServletResponse resp, int status, String reason) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().write(reason);
    }
}
