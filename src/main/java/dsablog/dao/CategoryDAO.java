package dsablog.dao;

import dsablog.config.DBContext;
import dsablog.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Queries the Category table. This DAO is stateless.
 */
public class CategoryDAO {

    /**
     * Get all categories, sorted by name in ascending order.
     */
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT id, name, description FROM Category ORDER BY name ASC";
        List<Category> list = new ArrayList<>();

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setDescription(rs.getString("description"));
                list.add(c);
            }
        }
        return list;
    }

    /**
     * Find a category by ID.
     */
    public Category findById(int id) throws SQLException {
        String sql = "SELECT id, name, description FROM Category WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Category c = new Category();
                    c.setId(rs.getInt("id"));
                    c.setName(rs.getString("name"));
                    c.setDescription(rs.getString("description"));
                    return c;
                }
            }
        }
        return null;
    }

    /**
     * Check whether a category name already exists (an ID can be excluded when editing).
     */
    public boolean existsByName(String name, Integer excludeId) throws SQLException {
        String sql = "SELECT 1 FROM Category WHERE name = ?"
                + (excludeId != null ? " AND id <> ?" : "");
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Add a new category.
     */
    public void insert(Category category) throws SQLException {
        String sql = "INSERT INTO Category (name, description) VALUES (?, ?)";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription() != null ? category.getDescription() : "");
            ps.executeUpdate();
        }
    }

    /**
     * Update category information.
     */
    public void update(Category category) throws SQLException {
        String sql = "UPDATE Category SET name = ?, description = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription() != null ? category.getDescription() : "");
            ps.setInt(3, category.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Delete a category (only if no posts belong to it).
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Category WHERE id = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Get all categories with their post counts (for administration and statistics).
     */
    public List<Category> findAllWithPostCount() throws SQLException {
        String sql = """
                SELECT c.id, c.name, c.description, COUNT(p.id) AS postCount
                  FROM Category c
                  LEFT JOIN Post p ON p.categoryId = c.id
                 GROUP BY c.id, c.name, c.description
                 ORDER BY c.name ASC
                """;

        List<Category> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setDescription(rs.getString("description"));
                c.setPostCount(rs.getInt("postCount"));
                list.add(c);
            }
        }
        return list;
    }
}
