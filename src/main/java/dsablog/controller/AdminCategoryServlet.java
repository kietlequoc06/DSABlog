package dsablog.controller;

import dsablog.dao.CategoryDAO;
import dsablog.dao.PostDAO;
import dsablog.model.Category;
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
 * Quản lý danh mục (/admin/category) - Dành riêng cho ADMIN.
 * Danh sách, thêm mới, chỉnh sửa và xóa danh mục (chỉ khi không còn bài viết nào).
 */
@WebServlet(name = "AdminCategoryServlet", urlPatterns = {"/admin/category"})
public class AdminCategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient CategoryDAO categoryDAO = new CategoryDAO();
    private final transient PostDAO postDAO = new PostDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String editIdParam = request.getParameter("editId");
        Integer editId = null;
        if (editIdParam != null && !editIdParam.isBlank()) {
            try {
                editId = Integer.valueOf(editIdParam.trim());
            } catch (NumberFormatException ignored) {
                editId = null;
            }
        }

        try {
            List<Category> categories = categoryDAO.findAllWithPostCount();
            request.setAttribute("categories", categories);

            if (editId != null) {
                Category editingCategory = categoryDAO.findById(editId);
                request.setAttribute("editingCategory", editingCategory);
            }

            request.getRequestDispatcher("/WEB-INF/views/admin/category-list.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi tải danh sách danh mục", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "create";
        }

        HttpSession session = request.getSession(true);

        try {
            switch (action) {
                case "create" -> handleCreate(request, session);
                case "update" -> handleUpdate(request, session);
                case "delete" -> handleDelete(request, session);
                default -> session.setAttribute("flashError", "Hành động không hợp lệ.");
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý danh mục", e);
        }

        response.sendRedirect(request.getContextPath() + "/admin/category");
    }

    private void handleCreate(HttpServletRequest request, HttpSession session) throws SQLException {
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        name = (name != null) ? name.trim() : "";
        description = (description != null) ? description.trim() : "";

        if (name.isEmpty() || name.length() > 50) {
            session.setAttribute("flashError", "Tên danh mục không được để trống và tối đa 50 ký tự.");
            return;
        }
        if (description.length() > 250) {
            session.setAttribute("flashError", "Mô tả danh mục tối đa 250 ký tự.");
            return;
        }

        if (categoryDAO.existsByName(name, null)) {
            session.setAttribute("flashError", "Tên danh mục \"" + name + "\" đã tồn tại.");
            return;
        }

        Category cat = new Category();
        cat.setName(name);
        cat.setDescription(description);
        categoryDAO.insert(cat);

        session.setAttribute("flashSuccess", "Thêm danh mục mới thành công!");
    }

    private void handleUpdate(HttpServletRequest request, HttpSession session) throws SQLException {
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (Exception e) {
            session.setAttribute("flashError", "Mã danh mục không hợp lệ.");
            return;
        }

        name = (name != null) ? name.trim() : "";
        description = (description != null) ? description.trim() : "";

        if (name.isEmpty() || name.length() > 50) {
            session.setAttribute("flashError", "Tên danh mục không được để trống và tối đa 50 ký tự.");
            return;
        }
        if (description.length() > 250) {
            session.setAttribute("flashError", "Mô tả danh mục tối đa 250 ký tự.");
            return;
        }

        if (categoryDAO.existsByName(name, id)) {
            session.setAttribute("flashError", "Tên danh mục \"" + name + "\" đã được dùng cho danh mục khác.");
            return;
        }

        Category cat = new Category();
        cat.setId(id);
        cat.setName(name);
        cat.setDescription(description);
        categoryDAO.update(cat);

        session.setAttribute("flashSuccess", "Cập nhật danh mục thành công!");
    }

    private void handleDelete(HttpServletRequest request, HttpSession session) throws SQLException {
        String idParam = request.getParameter("id");
        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (Exception e) {
            session.setAttribute("flashError", "Mã danh mục không hợp lệ.");
            return;
        }

        int postCount = postDAO.countByCategoryId(id);
        if (postCount > 0) {
            session.setAttribute("flashError", "Không thể xóa: danh mục này hiện có "
                    + postCount + " bài viết. Vui lòng chuyển hoặc xóa các bài viết trước.");
            return;
        }

        categoryDAO.delete(id);
        session.setAttribute("flashSuccess", "Xóa danh mục thành công!");
    }
}
