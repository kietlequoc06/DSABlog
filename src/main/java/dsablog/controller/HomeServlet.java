package dsablog.controller;

import dsablog.dao.PostDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Home page.
 *
 * <p>Note: use "" (application root) instead of "/" as the urlPattern. The "/" pattern would turn this servlet
 * into the default servlet and block static files such as /css/site.css.
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int LATEST_POSTS = 6;

    private final transient PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("latestPosts", postDAO.findLatest(LATEST_POSTS));
        } catch (SQLException e) {
            // The container will log the full error and display the 500 error page (see web.xml).
            throw new ServletException("Không đọc được danh sách bài viết", e);
        }
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
