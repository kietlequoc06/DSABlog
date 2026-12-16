package dsablog.model;

/**
 * Người dùng. Đối tượng này sẽ được lưu vào session với khóa "loggedUser" (bước 5),
 * nên KHÔNG chứa mật khẩu/hash để tránh rò rỉ thông tin nhạy cảm.
 */
public class User {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_AUTHOR = "AUTHOR";

    private int id;
    private String email;
    private String name;
    private String role;
    private boolean enabled = true;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
