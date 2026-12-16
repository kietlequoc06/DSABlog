package dsablog.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Tiện ích quản lý mã bảo vệ chống CSRF (Cross-Site Request Forgery).
 */
public final class CsrfUtil {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private CsrfUtil() {
    }

    /**
     * Lấy token hiện tại trong session hoặc tạo mới nếu chưa có.
     */
    public static String getToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        String token = (String) session.getAttribute(SESSION_ATTR);
        if (token == null || token.isBlank()) {
            token = UUID.randomUUID().toString();
            session.setAttribute(SESSION_ATTR, token);
        }
        return token;
    }

    /**
     * Lấy token, tự động tạo session nếu cần để nhúng vào form.
     */
    public static String getToken(HttpServletRequest request) {
        return getToken(request.getSession(true));
    }

    /**
     * Tạo mới token (ví dụ sau khi đăng nhập thành công chống session fixation).
     */
    public static String rotateToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        String newToken = UUID.randomUUID().toString();
        session.setAttribute(SESSION_ATTR, newToken);
        return newToken;
    }

    /**
     * Kiểm tra tính hợp lệ của CSRF token gửi lên qua parameter hoặc header.
     * Dùng MessageDigest.isEqual để chống timing attack.
     */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        String sessionToken = (String) session.getAttribute(SESSION_ATTR);
        if (sessionToken == null || sessionToken.isBlank()) {
            return false;
        }

        String requestToken = request.getParameter(PARAM_NAME);
        if (requestToken == null || requestToken.isBlank()) {
            requestToken = request.getHeader(HEADER_NAME);
        }

        if (requestToken == null || requestToken.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                requestToken.getBytes(StandardCharsets.UTF_8),
                sessionToken.getBytes(StandardCharsets.UTF_8));
    }
}
