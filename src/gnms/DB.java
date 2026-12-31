package gnms;

import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens database connections using the settings in config.properties
 * (see config.properties.example). The file is looked up in the working
 * directory first and then next to the running jar.
 */
public final class DB {

    private static final String CONFIG_FILE = "config.properties";
    private static Properties config;

    private DB() {
    }

    /** Never returns null: any problem is reported as an SQLException. */
    public static Connection getConnection() throws SQLException {
        Properties settings = config();
        Properties login = new Properties();
        login.setProperty("user", settings.getProperty("db.user", ""));
        login.setProperty("password", settings.getProperty("db.password", ""));
        login.setProperty("connectTimeout", "5000");
        // Strict mode: reject values that do not fit instead of silently cutting them.
        login.setProperty("sessionVariables", "sql_mode='STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE'");
        return DriverManager.getConnection(settings.getProperty("db.url", ""), login);
    }

    private static synchronized Properties config() throws SQLException {
        if (config == null) {
            Properties loaded = new Properties();
            Path file = findConfig();
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                loaded.load(reader);
            } catch (IOException e) {
                throw new SQLException("Cannot read " + file.toAbsolutePath()
                        + ". Copy config.properties.example to config.properties and fill it in.", e);
            }
            config = loaded;
        }
        return config;
    }

    private static Path findConfig() {
        String override = System.getProperty("gnms.config");
        if (override != null) {
            return Path.of(override);
        }
        Path local = Path.of(CONFIG_FILE);
        if (Files.exists(local)) {
            return local;
        }
        try {
            Path code = Path.of(DB.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return code.resolveSibling(CONFIG_FILE);
        } catch (URISyntaxException e) {
            return local;
        }
    }
}
