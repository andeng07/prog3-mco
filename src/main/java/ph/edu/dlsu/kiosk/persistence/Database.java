package ph.edu.dlsu.kiosk.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Database {
    private static final String CONFIG_FILE = "kiosk.properties";
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/kiosk?allowPublicKeyRetrieval=true&useSSL=false";

    private Database() {
    }

    public static Connection connect() throws SQLException {
        Properties properties = new Properties();
        Path file = Path.of(CONFIG_FILE);

        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        String url = pick("KIOSK_DB_URL", properties, "db.url", DEFAULT_URL);
        String user = pick("KIOSK_DB_USER", properties, "db.user", "root");
        String password = pick("KIOSK_DB_PASSWORD", properties, "db.password", "");

        return DriverManager.getConnection(url, user, password);
    }

    private static String pick(String envKey, Properties properties, String propertyKey, String fallback) {
        String fromEnvironment = System.getenv(envKey);

        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment;
        }

        return properties.getProperty(propertyKey, fallback);
    }
}
