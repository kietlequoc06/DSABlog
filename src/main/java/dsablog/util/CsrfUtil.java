package dsablog.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Utility for managing CSRF (Cross-Site Request Forgery) protection tokens.
 */
public final class CsrfUtil {

    public static final String SESSION_ATTR = "csrfToken";
    public static final String PARAM_NAME = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-Token";

    private CsrfUtil() {
    }

    /**
     * Get the current token from the session or create one if it does not exist.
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
     * Get the token, automatically creating a session if needed to embed it in a form.
     */
    public static String getToken(HttpServletRequest request) {
        return getToken(request.getSession(true));
    }

    /**
     * Create a new token (e.g. after successful login to prevent session fixation).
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
     * Validate the CSRF token submitted through a parameter or header.
     * Use MessageDigest.isEqual to prevent timing attacks.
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
