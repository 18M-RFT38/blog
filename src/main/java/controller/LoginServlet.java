package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.User;
import service.UserService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserService service = new UserService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        resp.setHeader("Cache-Control", "no-store");
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("userId", user == null ? 0 : user.getUserId());
        result.put("username", user == null ? "" : user.getUsername());
        mapper.writeValue(resp.getWriter(), result);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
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
