package tsiupackages.logistics;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

final class DatabaseConfig {
    private static final Path ENV_FILE = Path.of(".env");

    private DatabaseConfig() {
    }

    static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();
        String host = setting(properties, "DB_HOST", "localhost");
        String port = setting(properties, "DB_PORT", "3306");
        String database = requiredSetting(properties, "DB_NAME");
        String username = requiredSetting(properties, "DB_USER");
        String password = requiredSetting(properties, "DB_PASSWORD");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        return DriverManager.getConnection(url, username, password);
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();
        if (!Files.isRegularFile(ENV_FILE)) {
            return properties;
        }

        try (Reader reader = Files.newBufferedReader(ENV_FILE, StandardCharsets.UTF_8)) {
            properties.load(reader);
            return properties;
        } catch (IOException e) {
            throw new SQLException("Unable to read database settings from .env", e);
        }
    }

    private static String requiredSetting(Properties properties, String name) throws SQLException {
        String value = setting(properties, name, null);
        if (value == null || value.isBlank()) {
            throw new SQLException("Missing required database setting " + name
                    + "; set it in .env or as an environment variable.");
        }
        return value;
    }

    private static String setting(Properties properties, String name, String defaultValue) {
        String environmentValue = System.getenv(name);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String fileValue = properties.getProperty(name);
        return fileValue == null || fileValue.isBlank() ? defaultValue : fileValue.trim();
    }
}
