package dsablog.dao;

import dsablog.config.DBContext;
import dsablog.model.Comment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Queries the Comment table.
 */
public class CommentDAO {

    /**
     * Get public comments (isHidden = 0) for a post, newest first.
     * JOIN the Users table to retrieve each commenter's name.
     */
    public List<Comment> findByPostId(int postId) throws SQLException {
        return findByPostId(postId, false);
    }

    /**
     * Get all comments for a post, including hidden ones — for ADMIN / post authors.
     */
    public List<Comment> findByPostIdForModerator(int postId) throws SQLException {
        return findByPostId(postId, true);
    }

    private List<Comment> findByPostId(int postId, boolean includeHidden) throws SQLException {
        String sql = """
                SELECT c.id, c.postId, c.userId, c.content, c.isHidden, c.createdAt,
                       u.name AS userName
                  FROM Comment c
                  JOIN Users u ON u.id = c.userId
                 WHERE c.postId = ?
                """ + (includeHidden ? "" : " AND c.isHidden = 0") + """
                 ORDER BY c.createdAt DESC, c.id DESC
                """;

        List<Comment> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Get all system comments (including post titles) for the ADMIN dashboard.
     */
    public List<Comment> findAllForAdmin() throws SQLException {
        String sql = """
                SELECT c.id, c.postId, c.userId, c.content, c.isHidden, c.createdAt,
                       u.name AS userName, p.title AS postTitle
                  FROM Comment c
                  JOIN Users u ON u.id = c.userId
                  JOIN Post p  ON p.id = c.postId
                 ORDER BY c.createdAt DESC, c.id DESC
                """;

        List<Comment> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Comment c = mapRow(rs);
                c.setPostTitle(rs.getString("postTitle"));
                list.add(c);
            }
        }
        return list;
    }

    /**
     * Find a comment by ID (including hidden comments), to check permissions before hiding/unhiding.
     */
    public Comment findById(int id) throws SQLException {
        String sql = """
                SELECT c.id, c.postId, c.userId, c.content, c.isHidden, c.createdAt,
                       u.name AS userName
                  FROM Comment c
                  JOIN Users u ON u.id = c.userId
                 WHERE c.id = ?
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Add a new comment.
     */
    public void insert(Comment comment) throws SQLException {
        String sql = """
                INSERT INTO Comment (postId, userId, content, isHidden, createdAt)
                VALUES (?, ?, ?, 0, SYSDATETIME())
                """;
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, comment.getPostId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());
            ps.executeUpdate();
        }
    }

    /**
     * Change a comment's hidden/visible status.
     */
    public void setHidden(int id, boolean hidden) throws SQLException {
        String sql = "UPDATE Comment SET isHidden = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, hidden);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Permanently delete a comment by ID.
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Comment WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Count all comments in the system (for admin statistics).
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Comment";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Comment mapRow(ResultSet rs) throws SQLException {
        Comment c = new Comment();
        c.setId(rs.getInt("id"));
        c.setPostId(rs.getInt("postId"));
        c.setUserId(rs.getInt("userId"));
        c.setContent(rs.getString("content"));
        c.setHidden(rs.getBoolean("isHidden"));
        c.setCreatedAt(rs.getTimestamp("createdAt"));
        c.setUserName(rs.getString("userName"));
        return c;
    }
}
