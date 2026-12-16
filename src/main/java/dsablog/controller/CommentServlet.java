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

/**
 * Xử lý bình luận:
 * - POST /comment: gửi bình luận mới.
 * - POST /comment/hide: ẩn bình luận (chỉ ADMIN hoặc tác giả bài viết).
 * - POST /comment/unhide: hiện lại bình luận đã ẩn (chỉ ADMIN hoặc tác giả bài viết).
 * - POST /comment/delete: xóa vĩnh viễn bình luận (ADMIN, tác giả bài viết hoặc chính người viết bình luận).
 */
@WebServlet(name = "CommentServlet", urlPatterns = {"/comment", "/comment/hide", "/comment/unhide", "/comment/delete"})
public class CommentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient PostDAO postDAO = new PostDAO();
    private final transient CommentDAO commentDAO = new CommentDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User loggedUser = (session != null) ? (User) session.getAttribute("loggedUser") : null;

        if (loggedUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        if ("/comment/delete".equals(path)) {
            handleDeleteComment(request, response, loggedUser);
        } else if ("/comment/hide".equals(path)) {
            handleSetHidden(request, response, loggedUser, true);
        } else if ("/comment/unhide".equals(path)) {
            handleSetHidden(request, response, loggedUser, false);
        } else {
            handleCreateComment(request, response, loggedUser);
        }
    }

    private void handleCreateComment(HttpServletRequest request, HttpServletResponse response, User loggedUser)
            throws ServletException, IOException {
        String postIdParam = request.getParameter("postId");
        String content = request.getParameter("content");

        if (postIdParam == null || postIdParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu postId");
            return;
        }

        int postId;
        try {
            postId = Integer.parseInt(postIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "postId không hợp lệ");
            return;
        }

        if (content == null || content.trim().isEmpty() || content.trim().length() > 2000) {
            // Nội dung rỗng hoặc quá 2000 ký tự -> bỏ qua và quay lại trang bài viết
            response.sendRedirect(request.getContextPath() + "/post?id=" + postId + "#comments-section");
            return;
        }

        try {
            Post post = postDAO.findById(postId);
            if (post == null) {
                // Bài không tồn tại hoặc bị ẩn thì không cho bình luận
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Bài viết không tồn tại");
                return;
            }

            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setUserId(loggedUser.getId());
            comment.setContent(content.trim());

            commentDAO.insert(comment);

            // Post/Redirect/Get chống gửi lặp bình luận khi reload
            response.sendRedirect(request.getContextPath() + "/post?id=" + postId + "#comments-section");
        } catch (SQLException e) {
            throw new ServletException("Lỗi khi thêm bình luận", e);
        }
    }

    private void handleSetHidden(HttpServletRequest request, HttpServletResponse response,
            User loggedUser, boolean hidden) throws ServletException, IOException {
        String commentIdParam = request.getParameter("commentId");
        String postIdParam = request.getParameter("postId");

        if (commentIdParam == null || commentIdParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu commentId");
            return;
        }

        int commentId;
        try {
            commentId = Integer.parseInt(commentIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "commentId không hợp lệ");
            return;
        }

        try {
            Comment comment = commentDAO.findById(commentId);
            if (comment == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bình luận");
                return;
            }

            Post post = postDAO.findByIdForAdmin(comment.getPostId());
            if (post == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài viết");
                return;
            }

            // Kiểm tra phân quyền: chỉ ADMIN hoặc chính tác giả bài viết mới được ẩn/hiện bình luận
            if (!loggedUser.isAdmin() && loggedUser.getId() != post.getAuthorId()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thay đổi trạng thái bình luận này");
                return;
            }

            commentDAO.setHidden(commentId, hidden);
            request.getSession(true).setAttribute("flashSuccess",
                    hidden ? "Đã ẩn bình luận khỏi người xem công khai." : "Đã hiển thị lại bình luận.");

            int redirectPostId = comment.getPostId();
            if (postIdParam != null && !postIdParam.isBlank()) {
                try {
                    redirectPostId = Integer.parseInt(postIdParam.trim());
                } catch (NumberFormatException ignored) {
                    redirectPostId = comment.getPostId();
                }
            }

            String redirectTo = request.getParameter("redirect");
            if ("admin".equals(redirectTo) && loggedUser.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/admin/comments");
            } else {
                response.sendRedirect(request.getContextPath() + "/post?id=" + redirectPostId + "#comments-section");
            }

        } catch (SQLException e) {
            throw new ServletException(hidden ? "Lỗi khi ẩn bình luận" : "Lỗi khi hiện bình luận", e);
        }
    }

    private void handleDeleteComment(HttpServletRequest request, HttpServletResponse response, User loggedUser)
            throws ServletException, IOException {
        String commentIdParam = request.getParameter("commentId");
        String postIdParam = request.getParameter("postId");

        if (commentIdParam == null || commentIdParam.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu commentId");
            return;
        }

        int commentId;
        try {
            commentId = Integer.parseInt(commentIdParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "commentId không hợp lệ");
            return;
        }

        try {
            Comment comment = commentDAO.findById(commentId);
            if (comment == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bình luận");
                return;
            }

            Post post = postDAO.findByIdForAdmin(comment.getPostId());
            if (post == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài viết");
                return;
            }

            // Quyền xóa bình luận: ADMIN, tác giả bài viết hoặc chính người viết bình luận
            boolean canDelete = loggedUser.isAdmin()
                    || loggedUser.getId() == comment.getUserId()
                    || loggedUser.getId() == post.getAuthorId();

            if (!canDelete) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền xóa bình luận này");
                return;
            }

            commentDAO.delete(commentId);
            request.getSession(true).setAttribute("flashSuccess", "Đã xóa bình luận.");

            int redirectPostId = comment.getPostId();
            if (postIdParam != null && !postIdParam.isBlank()) {
                try {
                    redirectPostId = Integer.parseInt(postIdParam.trim());
                } catch (NumberFormatException ignored) {
                    redirectPostId = comment.getPostId();
                }
            }

            String redirectTo = request.getParameter("redirect");
            if ("admin".equals(redirectTo) && loggedUser.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/admin/comments");
            } else {
                response.sendRedirect(request.getContextPath() + "/post?id=" + redirectPostId + "#comments-section");
            }

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi xóa bình luận", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/");
    }
}
