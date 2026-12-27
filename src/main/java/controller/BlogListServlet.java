package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import service.BlogService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
            mapper.writeValue(resp.getWriter(), service.list());
        } catch (SQLException e) {
            getServletContext().log("博客列表查询失败", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            mapper.writeValue(resp.getWriter(), Collections.singletonMap("reason", "文章加载失败"));
        }
    }
}
