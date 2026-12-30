package dsablog.controller;

import dsablog.dao.CategoryDAO;
import dsablog.dao.PostDAO;
import dsablog.model.Category;
import dsablog.model.Post;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/**
 * Post list page (/posts): search by title, filter by category / difficulty, and paginate.
 */
@WebServlet(name = "PostListServlet", urlPatterns = {"/posts"})
public class PostListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 6;
    private static final Set<String> VALID_DIFFICULTIES = Set.of("EASY", "MEDIUM", "HARD");

    private final transient PostDAO postDAO = new PostDAO();
    private final transient CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("q");
        if (keyword != null) {
            keyword = keyword.trim();
            if (keyword.isEmpty()) {
                keyword = null;
            }
        }

        Integer categoryId = null;
        String catParam = request.getParameter("category");
        if (catParam != null && !catParam.isBlank()) {
            try {
                categoryId = Integer.valueOf(catParam.trim());
            } catch (NumberFormatException ignored) {
                // Invalid category parameter -> skip category filtering
                categoryId = null;
            }
        }

        String difficulty = request.getParameter("difficulty");
        if (difficulty != null) {
            difficulty = difficulty.trim().toUpperCase();
            if (!VALID_DIFFICULTIES.contains(difficulty)) {
                // Only accept EASY/MEDIUM/HARD; otherwise, do not apply difficulty filtering
                difficulty = null;
            }
        }

        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null && !pageParam.isBlank()) {
            try {
                page = Integer.parseInt(pageParam.trim());
                if (page < 1) {
                    page = 1;
                }
            } catch (NumberFormatException ignored) {
                page = 1;
            }
        }

        try {
            int totalPosts = postDAO.countSearch(keyword, categoryId, difficulty);
            int totalPages = (int) Math.ceil((double) totalPosts / PAGE_SIZE);
            if (totalPages == 0) {
                totalPages = 1;
            }
            if (page > totalPages) {
                page = totalPages;
            }

            List<Post> posts = postDAO.search(keyword, categoryId, difficulty, page, PAGE_SIZE);
            List<Category> categories = categoryDAO.findAll();

            request.setAttribute("posts", posts);
            request.setAttribute("categories", categories);
            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCategory", categoryId);
            request.setAttribute("selectedDifficulty", difficulty);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalPosts", totalPosts);

            request.getRequestDispatcher("/WEB-INF/views/posts.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải danh sách bài viết", e);
        }
    }
}
