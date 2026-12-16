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
 * Truy vấn bảng Category. DAO này không giữ trạng thái.
 */
public class CategoryDAO {

    /**
     * Lấy toàn bộ danh mục, sắp xếp theo tên tăng dần.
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
     * Tìm danh mục theo id.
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
     * Kiểm tra tên danh mục đã tồn tại chưa (có thể loại trừ một ID khi sửa).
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
     * Thêm danh mục mới.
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
     * Cập nhật thông tin danh mục.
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
     * Xóa danh mục (chỉ thực hiện khi không còn bài viết nào thuộc danh mục này).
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
     * Lấy toàn bộ danh mục kèm số lượng bài viết thuộc từng danh mục (dùng cho quản trị và thống kê).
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
