package dsablog.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Tạo kết nối tới SQL Server.
 *
 * <p>Mỗi lần gọi {@link #getConnection()} trả về một kết nối MỚI, nơi gọi phải tự đóng nó
 * (dùng try-with-resources). Ở mức cơ bản chưa dùng connection pool; sau này nâng cấp
 * thì chỉ cần sửa file này.
 *
 * <p>Cấu hình được đọc theo thứ tự ưu tiên:
 * biến môi trường, rồi -D (system property), rồi file db.properties, rồi giá trị mặc định.
 * Các khóa: DB_HOST (mặc định: localhost), DB_PORT (mặc định: 1433), DB_NAME (mặc định: dsablog),
 * DB_USER (mặc định: sa), DB_PWD (mặc định: 123456, chỉ dùng cho phát triển/demo cục bộ).
 */
public final class DBContext {

    private static final Logger LOG = Logger.getLogger(DBContext.class.getName());
    private static final Properties FILE_CONFIG = loadFileConfig();

    static {
        try {
            // Nạp driver tường minh để chắc chắn chạy được khi triển khai trên Tomcat.
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Không tìm thấy driver mssql-jdbc trong classpath: " + e);
        }
    }

    private DBContext() {
    }

    private static Properties loadFileConfig() {
        Properties props = new Properties();
        try (InputStream in = DBContext.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Không đọc được db.properties, sẽ dùng cấu hình khác", e);
        }
        return props;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String config(String key, String defaultValue) {
        String value = System.getenv(key);
        if (isBlank(value)) {
            value = System.getProperty(key);
        }
        if (isBlank(value)) {
            value = FILE_CONFIG.getProperty(key);
        }
        return isBlank(value) ? defaultValue : value;
    }

    public static Connection getConnection() throws SQLException {
        String password = config("DB_PWD", "123456");
        if (password == null) {
            throw new SQLException("Chưa cấu hình mật khẩu CSDL. Hãy đặt DB_PWD "
                    + "(biến môi trường, -DDB_PWD=... hoặc file db.properties).");
        }

        // trustServerCertificate=true chỉ dành cho môi trường phát triển (SQL Server cục bộ
        // dùng chứng chỉ tự ký). Khi triển khai thật hãy cài chứng chỉ hợp lệ và bỏ tùy chọn này.
        String url = "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true"
                .formatted(
                        config("DB_HOST", "localhost"),
                        config("DB_PORT", "1433"),
                        config("DB_NAME", "dsablog"));

        return DriverManager.getConnection(url, config("DB_USER", "sa"), password);
    }
}
