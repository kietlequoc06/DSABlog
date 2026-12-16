package dsablog.controller;

import dsablog.dao.CategoryDAO;
import dsablog.dao.PostDAO;
import dsablog.model.Category;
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
import java.util.Set;

/**
 * Chỉnh sửa bài viết (/admin/posts/edit?id=...).
 * Kiểm tra phân quyền ở phía máy chủ: chỉ ADMIN hoặc chính tác giả bài viết mới được sửa.
 */
@WebServlet(name = "AdminPostEditServlet", urlPatterns = {"/admin/posts/edit"})
public class AdminPostEditServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Set<String> VALID_DIFFICULTIES = Set.of("EASY", "MEDIUM", "HARD");

    private final transient PostDAO postDAO = new PostDAO();
    private final transient CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (loggedUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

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
            Post post = postDAO.findByIdForAdmin(id);
            if (post == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            // Kiểm tra phân quyền: AUTHOR chỉ được sửa bài của chính mình
            if (!loggedUser.isAdmin() && loggedUser.getId() != post.getAuthorId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền sửa bài viết này");
                return;
            }

            List<Category> categories = categoryDAO.findAll();
            request.setAttribute("post", post);
            request.setAttribute("categories", categories);
            request.setAttribute("isNew", false);
            request.getRequestDispatcher("/WEB-INF/views/admin/post-form.jsp").forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải thông tin bài viết", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (loggedUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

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
            Post existing = postDAO.findByIdForAdmin(id);
            if (existing == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            if (!loggedUser.isAdmin() && loggedUser.getId() != existing.getAuthorId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền sửa bài viết này");
                return;
            }

            String title = request.getParameter("title");
            String catParam = request.getParameter("categoryId");
            String difficulty = request.getParameter("difficulty");
            String timeComplexity = request.getParameter("timeComplexity");
            String spaceComplexity = request.getParameter("spaceComplexity");
            String problemUrl = request.getParameter("problemUrl");
            String content = request.getParameter("content");

            title = (title != null) ? title.trim() : "";
            content = (content != null) ? content.trim() : "";
            difficulty = (difficulty != null && !difficulty.isBlank()) ? difficulty.trim().toUpperCase() : null;
            if (difficulty != null && !VALID_DIFFICULTIES.contains(difficulty)) {
                difficulty = null;
            }

            timeComplexity = (timeComplexity != null && !timeComplexity.isBlank()) ? timeComplexity.trim() : null;
            spaceComplexity = (spaceComplexity != null && !spaceComplexity.isBlank()) ? spaceComplexity.trim() : null;
            problemUrl = (problemUrl != null && !problemUrl.isBlank()) ? problemUrl.trim() : null;

            int categoryId = 0;
            try {
                if (catParam != null) {
                    categoryId = Integer.parseInt(catParam.trim());
                }
            } catch (NumberFormatException ignored) {
                categoryId = 0;
            }

            String error = null;
            if (title.isEmpty() || title.length() > 150) {
                error = "Tiêu đề không được để trống và không quá 150 ký tự.";
            } else if (categoryId <= 0) {
                error = "Vui lòng chọn danh mục hợp lệ.";
            } else if (content.isEmpty()) {
                error = "Nội dung bài viết không được để trống.";
            } else if (timeComplexity != null && timeComplexity.length() > 50) {
                error = "Độ phức tạp thời gian không quá 50 ký tự.";
            } else if (spaceComplexity != null && spaceComplexity.length() > 50) {
                error = "Độ phức tạp không gian không quá 50 ký tự.";
            } else if (problemUrl != null && (problemUrl.length() > 500
                    || (!problemUrl.startsWith("http://") && !problemUrl.startsWith("https://")))) {
                error = "Link đề bài phải bắt đầu bằng http:// hoặc https:// và không quá 500 ký tự.";
            }

            Post post = new Post();
            post.setId(id);
            post.setAuthorId(existing.getAuthorId());
            post.setTitle(title);
            post.setCategoryId(categoryId);
            post.setDifficulty(difficulty);
            post.setTimeComplexity(timeComplexity);
            post.setSpaceComplexity(spaceComplexity);
            post.setProblemUrl(problemUrl);
            post.setContent(content);

            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("post", post);
                request.setAttribute("categories", categoryDAO.findAll());
                request.setAttribute("isNew", false);
                request.getRequestDispatcher("/WEB-INF/views/admin/post-form.jsp").forward(request, response);
                return;
            }

            postDAO.update(post);
            session.setAttribute("flashSuccess", "Cập nhật bài viết thành công!");
            response.sendRedirect(request.getContextPath() + "/admin/posts");

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi cập nhật bài viết", e);
        }
    }
}
