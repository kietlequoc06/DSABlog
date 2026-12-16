package dsablog.controller;

import dsablog.dao.CommentDAO;
import dsablog.dao.PostDAO;
import dsablog.model.Comment;
import dsablog.model.Post;
import dsablog.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Trang chi tiết bài viết (/post?id=...).
 */
@WebServlet(name = "PostDetailServlet", urlPatterns = {"/post"})
public class PostDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PostDAO postDAO = new PostDAO();
    private final transient CommentDAO commentDAO = new CommentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Post post = postDAO.findById(id);
            if (post == null) {
                // Bài không tồn tại hoặc đã bị ẩn
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // Tăng số lượt xem mỗi lần xem
            postDAO.increaseViewCount(id);
            post.setViewCount(post.getViewCount() + 1);

            HttpSession session = request.getSession(false);
            User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
            boolean canModerateComments = loggedUser != null
                    && (loggedUser.isAdmin() || loggedUser.getId() == post.getAuthorId());

            // ADMIN / tác giả bài thấy cả bình luận đã ẩn để có thể hiện lại
            List<Comment> comments = canModerateComments
                    ? commentDAO.findByPostIdForModerator(id)
                    : commentDAO.findByPostId(id);

            request.setAttribute("post", post);
            request.setAttribute("comments", comments);
            request.setAttribute("canModerateComments", canModerateComments);
            request.getRequestDispatcher("/WEB-INF/views/post-detail.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải chi tiết bài viết", e);
        }
    }
}
