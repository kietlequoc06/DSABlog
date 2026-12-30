package dsablog.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
import dsablog.dao.UserDAO;
import dsablog.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Handle new account registration (/register).
 * All self-registered accounts are assigned the AUTHOR role.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final transient UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedUser") != null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        email = (email != null) ? email.trim() : "";
        name = (name != null) ? name.trim() : "";
        password = (password != null) ? password : "";
        confirmPassword = (confirmPassword != null) ? confirmPassword : "";

        String error = null;
        if (email.isEmpty() || !EMAIL_PATTERN.matcher(email).matches() || email.length() > 255) {
            error = "Email không hợp lệ hoặc vượt quá 255 ký tự.";
        } else if (name.isEmpty() || name.length() > 100) {
            error = "Họ tên không được để trống và tối đa 100 ký tự.";
        } else if (password.length() < 8) {
            error = "Mật khẩu phải có độ dài tối thiểu 8 ký tự.";
        } else if (!password.equals(confirmPassword)) {
            error = "Mật khẩu nhập lại không khớp.";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("email", email);
            request.setAttribute("name", name);
            request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
            return;
        }

        try {
            if (userDAO.existsByEmail(email)) {
                request.setAttribute("error", "Email này đã được sử dụng. Vui lòng chọn email khác.");
                request.setAttribute("email", email);
                request.setAttribute("name", name);
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }

            // Hash the password using BCrypt with a cost factor of 10
            String passwordHash = BCrypt.withDefaults().hashToString(10, password.toCharArray());

            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setRole(User.ROLE_AUTHOR);

            userDAO.insert(newUser, passwordHash);

            // Set the success message and redirect to /login
            HttpSession session = request.getSession(true);
            session.setAttribute("flashSuccess", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
            response.sendRedirect(request.getContextPath() + "/login");

        } catch (SQLException e) {
            throw new ServletException("Lỗi khi đăng ký tài khoản", e);
        }
    }
}
