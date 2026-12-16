package dsablog.dao;

import dsablog.config.DBContext;
import dsablog.model.User;
import dsablog.model.UserAuth;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Truy vấn bảng Users.
 */
public class UserDAO {

    /**
     * Tìm thông tin xác thực theo email. Trả về UserAuth (kèm hash mật khẩu và trạng thái enabled)
     * chỉ dùng riêng cho đăng nhập.
     */
    public UserAuth findByEmail(String email) throws SQLException {
        String sql = """
                SELECT id, email, passwordHash, name, role, isEnabled
                  FROM Users
                 WHERE email = ?
                """;

        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setEmail(rs.getString("email"));
                    user.setName(rs.getString("name"));
                    user.setRole(rs.getString("role"));
                    boolean isEnabled = rs.getBoolean("isEnabled");
                    user.setEnabled(isEnabled);

                    String passwordHash = rs.getString("passwordHash");
                    return new UserAuth(user, passwordHash, isEnabled);
                }
            }
        }
        return null;
    }

    /**
     * Kiểm tra xem email đã tồn tại trong CSDL hay chưa.
     */
    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM Users WHERE email = ?";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Thêm tài khoản người dùng mới (mặc định isEnabled = 1).
     */
    public void insert(User user, String passwordHash) throws SQLException {
        String sql = """
                INSERT INTO Users (email, passwordHash, name, role, isEnabled, createdAt)
                VALUES (?, ?, ?, ?, 1, SYSDATETIME())
                """;
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, passwordHash);
            ps.setString(3, user.getName());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
        }
    }

    /**
     * Đếm tổng số người dùng (dùng cho thống kê ở khu quản trị).
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Users";
        try (Connection con = DBContext.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}
