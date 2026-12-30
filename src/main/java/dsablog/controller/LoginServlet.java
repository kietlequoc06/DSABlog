package dsablog.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import dsablog.dao.UserDAO;
import dsablog.model.User;
import dsablog.model.UserAuth;
import dsablog.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Handle account login (/login).
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final transient UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedUser") != null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String returnUrl = request.getParameter("returnUrl");
        request.setAttribute("returnUrl", returnUrl);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String returnUrl = request.getParameter("returnUrl");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ email và mật khẩu.");
            request.setAttribute("email", email);
            request.setAttribute("returnUrl", returnUrl);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        email = email.trim();

        try {
            UserAuth auth = userDAO.findByEmail(email);
            boolean valid = false;

            if (auth != null && auth.isEnabled()) {
                BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), auth.getPasswordHash());
                valid = result.verified;
            }

            if (!valid) {
                // Use a generic message to avoid revealing whether the email address exists
                request.setAttribute("error", "Email hoặc mật khẩu không đúng.");
                request.setAttribute("email", email);
                request.setAttribute("returnUrl", returnUrl);
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            // After successful login: invalidate the old session and create a new one to prevent session fixation
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("loggedUser", auth.getUser());
            CsrfUtil.rotateToken(newSession);

            // Redirect safely to prevent open redirects
            String redirectTarget = sanitizeReturnUrl(returnUrl, request.getContextPath());
            response.sendRedirect(redirectTarget);

        } catch (SQLException e) {
            throw new ServletException("Lỗi máy chủ khi xác thực đăng nhập", e);
        }
    }

    /**
     * Only accept internal paths (starting with /, not starting with //, and not containing backslashes).
     */
    private String sanitizeReturnUrl(String returnUrl, String contextPath) {
        if (returnUrl == null || returnUrl.isBlank()) {
            return contextPath + "/";
        }
        returnUrl = returnUrl.trim();
        if (!returnUrl.startsWith("/") || returnUrl.startsWith("//") || returnUrl.contains("\\")) {
            return contextPath + "/";
        }
        if (!returnUrl.startsWith(contextPath)) {
            return contextPath + returnUrl;
        }
        return returnUrl;
    }
}
