package controller;

import service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserService service = new UserService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        try {
            service.register(req.getParameter("username"), req.getParameter("password"), req.getParameter("confirmation"));
            resp.sendRedirect(req.getContextPath() + "/blog_login.jsp?registered=1");
        } catch (IllegalArgumentException e) {
            showError(req, resp, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("注册失败", e);
            showError(req, resp, "数据库操作失败，请稍后重试");
        }
    }

    private void showError(HttpServletRequest req, HttpServletResponse resp, String reason) throws IOException, ServletException {
        req.setAttribute("error", reason);
        req.getRequestDispatcher("/blog_register.jsp").forward(req, resp);
    }
}
