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
 * Creates a connection to SQL Server.
 *
 * <p>
 * Each call to {@link #getConnection()} returns a NEW connection, which the
 * caller must close (use try-with-resources). No connection pool is used at
 * this basic level; to upgrade later only this file needs to be changed.
 *
 * <p>
 * Configuration is read in the following priority order: environment variables,
 * then -D (system properties), then db.properties, and finally default values.
 * Keys: DB_HOST (default: localhost), DB_PORT (default: 1433), DB_NAME
 * (default: dsablog), DB_USER (default: sa), DB_PWD (default: 123456, for local
 * development/demo only).
 */
public final class DBContext {

    private static final Logger LOG = Logger.getLogger(DBContext.class.getName());
    private static final Properties FILE_CONFIG = loadFileConfig();

    static {
        try {
            // Explicitly load the driver to ensure it works when deployed on Tomcat.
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

        // trustServerCertificate=true is for development environments only (local SQL Server
        // uses a self-signed certificate). For production deployment, install a valid certificate and remove this option.
        String url = "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=true;trustServerCertificate=true"
                .formatted(
                        config("DB_HOST", "localhost"),
                        config("DB_PORT", "1433"),
                        config("DB_NAME", "dsablog"));

        return DriverManager.getConnection(url, config("DB_USER", "sa"), password);
    }
}
