package app.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Konfigurasi koneksi MySQL/MariaDB (XAMPP).
 *
 * Nilai dibaca dari config/db.properties. Environment variable dapat dipakai
 * untuk menimpa konfigurasi tanpa mengubah file:
 * - FINSMART_DB_URL
 * - FINSMART_DB_USER
 * - FINSMART_DB_PASSWORD
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mariadb://localhost:3306/finsmart";
    private static final String DEFAULT_USER = "finsmart";
    private static final String DEFAULT_PASSWORD = "finsmart123";
    private static final Pattern DATABASE_NAME = Pattern.compile("/([^/?]+)(?:\\?.*)?$");

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DatabaseConfig load(Path file) throws IOException {
        Properties properties = new Properties();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            }
        }

        String url = systemValue("FINSMART_DB_URL",
                properties.getProperty("db.url", DEFAULT_URL));
        String user = systemValue("FINSMART_DB_USER",
                properties.getProperty("db.user", DEFAULT_USER));
        String password = systemValue("FINSMART_DB_PASSWORD",
                properties.getProperty("db.password", DEFAULT_PASSWORD));

        if (url.isBlank()) {
            throw new IOException("db.url pada config/db.properties tidak boleh kosong.");
        }
        if (user.isBlank()) {
            throw new IOException("db.user pada config/db.properties tidak boleh kosong.");
        }
        return new DatabaseConfig(url.trim(), user.trim(), password);
    }

    private static String systemValue(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }

    public String getUrl() {
        return url;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    public String getDatabaseName() {
        Matcher matcher = DATABASE_NAME.matcher(url);
        return matcher.find() ? matcher.group(1) : "finsmart";
    }

    /**
     * Label singkat untuk sidebar/laporan; tidak memuat password.
     */
    public String getDisplayName() {
        return "MySQL - " + getDatabaseName();
    }
}
