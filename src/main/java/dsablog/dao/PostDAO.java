package dsablog.dao;

import dsablog.config.DBContext;
import dsablog.model.Post;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Queries the Post table. This DAO is stateless and can be shared across requests.
 *
 * <p>Conventions for all DAOs in the project:
 * <ul>
 *   <li>Each method opens and closes its own connection (try-with-resources).</li>
 *   <li>Always use PreparedStatement with ? placeholders; never concatenate SQL strings.</li>
 *   <li>Propagate SQLException to the servlet; do not swallow errors.</li>
 * </ul>
 */
public class PostDAO {

    /**
     * Get the newest non-hidden posts. Do not read the content column to keep the query lightweight.
     */
    public List<Post> findLatest(int limit) throws SQLException {
        String sql = """
                SELECT TOP (?) p.id, p.title, p.difficulty, p.timeComplexity, p.spaceComplexity,
                               p.viewCount, p.createdAt,
                               c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 WHERE p.isHidden = 0
                 ORDER BY p.createdAt DESC, p.id DESC
                """;

        List<Post> posts = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    posts.add(mapListRow(rs));
                }
            }
        }
        return posts;
    }

    /**
     * Find a post by ID for public viewers (only retrieve posts where isHidden = 0).
     * Read the full content and JOIN category and author names.
     * Return null if the post is not found or is hidden.
     */
    public Post findById(int id) throws SQLException {
        String sql = """
                SELECT p.id, p.authorId, p.categoryId, p.title, p.content, p.difficulty,
                       p.timeComplexity, p.spaceComplexity, p.problemUrl, p.isHidden,
                       p.viewCount, p.createdAt,
                       c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 WHERE p.id = ? AND p.isHidden = 0
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDetailRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Find a post by ID without filtering isHidden (for admin tasks or permission checks).
     */
    public Post findByIdForAdmin(int id) throws SQLException {
        String sql = """
                SELECT p.id, p.authorId, p.categoryId, p.title, p.content, p.difficulty,
                       p.timeComplexity, p.spaceComplexity, p.problemUrl, p.isHidden,
                       p.viewCount, p.createdAt,
                       c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 WHERE p.id = ?
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDetailRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Increment a post's view count by 1.
     */
    public void increaseViewCount(int id) throws SQLException {
        String sql = "UPDATE Post SET viewCount = viewCount + 1 WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Search, filter, and paginate public posts (only isHidden = 0).
     * Sort newest first (createdAt DESC, id DESC).
     */
    public List<Post> search(String keyword, Integer categoryId, String difficulty, int page, int pageSize)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT p.id, p.title, p.difficulty, p.timeComplexity, p.spaceComplexity,
                       p.viewCount, p.createdAt,
                       c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 WHERE p.isHidden = 0
                """);

        List<Object> params = new ArrayList<>();
        appendSearchConditions(sql, params, keyword, categoryId, difficulty);

        sql.append(" ORDER BY p.createdAt DESC, p.id DESC");
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");

        int offset = Math.max(0, (page - 1) * pageSize);
        params.add(offset);
        params.add(pageSize);

        List<Post> posts = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    posts.add(mapListRow(rs));
                }
            }
        }
        return posts;
    }

    /**
     * Count all public posts matching the search/filter conditions.
     */
    public int countSearch(String keyword, Integer categoryId, String difficulty) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                  FROM Post p
                 WHERE p.isHidden = 0
                """);

        List<Object> params = new ArrayList<>();
        appendSearchConditions(sql, params, keyword, categoryId, difficulty);

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            setParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /* =====================================================================
       CÁC METHOD PHỤC VỤ KHU QUẢN TRỊ VÀ THỐNG KÊ (Bước 7)
       ===================================================================== */

    /**
     * Get all posts (including hidden posts) for ADMIN management.
     */
    public List<Post> findAllForAdmin() throws SQLException {
        String sql = """
                SELECT p.id, p.authorId, p.categoryId, p.title, p.difficulty,
                       p.timeComplexity, p.spaceComplexity, p.isHidden, p.viewCount, p.createdAt,
                       c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 ORDER BY p.createdAt DESC, p.id DESC
                """;

        List<Post> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Post p = mapListRow(rs);
                p.setAuthorId(rs.getInt("authorId"));
                p.setCategoryId(rs.getInt("categoryId"));
                p.setHidden(rs.getBoolean("isHidden"));
                list.add(p);
            }
        }
        return list;
    }

    /**
     * Get posts written by a specific author (for AUTHOR).
     */
    public List<Post> findByAuthorId(int authorId) throws SQLException {
        String sql = """
                SELECT p.id, p.authorId, p.categoryId, p.title, p.difficulty,
                       p.timeComplexity, p.spaceComplexity, p.isHidden, p.viewCount, p.createdAt,
                       c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 WHERE p.authorId = ?
                 ORDER BY p.createdAt DESC, p.id DESC
                """;

        List<Post> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Post p = mapListRow(rs);
                    p.setAuthorId(rs.getInt("authorId"));
                    p.setCategoryId(rs.getInt("categoryId"));
                    p.setHidden(rs.getBoolean("isHidden"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    /**
     * Add a new post.
     */
    public void insert(Post post) throws SQLException {
        String sql = """
                INSERT INTO Post (authorId, categoryId, title, content, difficulty,
                                  timeComplexity, spaceComplexity, problemUrl, isHidden, viewCount, createdAt)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 0, SYSDATETIME())
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, post.getAuthorId());
            ps.setInt(2, post.getCategoryId());
            ps.setString(3, post.getTitle());
            ps.setString(4, post.getContent());
            if (post.getDifficulty() != null && !post.getDifficulty().isBlank()) {
                ps.setString(5, post.getDifficulty().trim());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setString(6, post.getTimeComplexity());
            ps.setString(7, post.getSpaceComplexity());
            ps.setString(8, post.getProblemUrl());
            ps.executeUpdate();
        }
    }

    /**
     * Update post information and content.
     */
    public void update(Post post) throws SQLException {
        String sql = """
                UPDATE Post
                   SET categoryId = ?,
                       title = ?,
                       content = ?,
                       difficulty = ?,
                       timeComplexity = ?,
                       spaceComplexity = ?,
                       problemUrl = ?
                 WHERE id = ?
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, post.getCategoryId());
            ps.setString(2, post.getTitle());
            ps.setString(3, post.getContent());
            if (post.getDifficulty() != null && !post.getDifficulty().isBlank()) {
                ps.setString(4, post.getDifficulty().trim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, post.getTimeComplexity());
            ps.setString(6, post.getSpaceComplexity());
            ps.setString(7, post.getProblemUrl());
            ps.setInt(8, post.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Set a post's hidden/visible status.
     */
    public void setHidden(int id, boolean hidden) throws SQLException {
        String sql = "UPDATE Post SET isHidden = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, hidden);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Delete a post and all related comments (using a transaction).
     */
    public void delete(int id) throws SQLException {
        String deleteCommentsSql = "DELETE FROM Comment WHERE postId = ?";
        String deletePostSql = "DELETE FROM Post WHERE id = ?";

        try (Connection con = DBContext.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement psComments = con.prepareStatement(deleteCommentsSql)) {
                    psComments.setInt(1, id);
                    psComments.executeUpdate();
                }
                try (PreparedStatement psPost = con.prepareStatement(deletePostSql)) {
                    psPost.setInt(1, id);
                    psPost.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /**
     * Count the posts in a category (check before deleting the category).
     */
    public int countByCategoryId(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Post WHERE categoryId = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Count all posts in the system.
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Post";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Get the most-viewed posts (for statistics).
     */
    public List<Post> findTopViewed(int limit) throws SQLException {
        String sql = """
                SELECT TOP (?) p.id, p.title, p.difficulty, p.timeComplexity, p.spaceComplexity,
                               p.viewCount, p.createdAt,
                               c.name AS categoryName, u.name AS authorName
                  FROM Post p
                  JOIN Category c ON c.id = p.categoryId
                  JOIN Users u    ON u.id = p.authorId
                 ORDER BY p.viewCount DESC, p.id DESC
                """;

        List<Post> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapListRow(rs));
                }
            }
        }
        return list;
    }

    private void appendSearchConditions(StringBuilder sql, List<Object> params,
            String keyword, Integer categoryId, String difficulty) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND p.title LIKE ?");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND p.categoryId = ?");
            params.add(categoryId);
        }
        if (difficulty != null && !difficulty.isBlank()) {
            sql.append(" AND p.difficulty = ?");
            params.add(difficulty.trim());
        }
    }

    private void setParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private Post mapListRow(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setId(rs.getInt("id"));
        p.setTitle(rs.getString("title"));
        p.setDifficulty(rs.getString("difficulty"));          // có thể null
        p.setTimeComplexity(rs.getString("timeComplexity"));  // có thể null
        p.setSpaceComplexity(rs.getString("spaceComplexity"));
        p.setViewCount(rs.getInt("viewCount"));
        p.setCreatedAt(rs.getTimestamp("createdAt"));
        p.setCategoryName(rs.getString("categoryName"));
        p.setAuthorName(rs.getString("authorName"));
        return p;
    }

    private Post mapDetailRow(ResultSet rs) throws SQLException {
        Post p = mapListRow(rs);
        p.setAuthorId(rs.getInt("authorId"));
        p.setCategoryId(rs.getInt("categoryId"));
        p.setContent(rs.getString("content"));
        p.setProblemUrl(rs.getString("problemUrl"));
        p.setHidden(rs.getBoolean("isHidden"));
        return p;
    }
}
