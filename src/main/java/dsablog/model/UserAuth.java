package dsablog.model;

/**
 * Contains account information and the password hash; used ONLY internally during login authentication.
 * Never store this object in HttpSession.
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
