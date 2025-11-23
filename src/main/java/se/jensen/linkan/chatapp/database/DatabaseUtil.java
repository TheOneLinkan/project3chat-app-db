package se.jensen.linkan.chatapp.database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static DatabaseUtil instance;
    private final Properties props = new Properties();

    private DatabaseUtil() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) props.load(input);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte ladda databasinställningar.", e);
        }
    }

    public static synchronized DatabaseUtil getInstance() {
        if (instance == null) instance = new DatabaseUtil();
        return instance;
    }

    public Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null) url = props.getProperty("db.url");
        if (user == null) user = props.getProperty("db.user");
        if (password == null) password = props.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }
}

