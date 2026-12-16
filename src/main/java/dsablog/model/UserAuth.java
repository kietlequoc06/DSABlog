package dsablog.model;

/**
 * Chứa thông tin tài khoản kèm hash mật khẩu, CHỈ dùng nội bộ trong quá trình xác thực đăng nhập.
 * Tuyệt đối không lưu đối tượng này vào HttpSession.
 */
public class UserAuth {

    private final User user;
    private final String passwordHash;
    private final boolean enabled;

    public UserAuth(User user, String passwordHash, boolean enabled) {
        this.user = user;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
    }

    public User getUser() {
        return user;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
