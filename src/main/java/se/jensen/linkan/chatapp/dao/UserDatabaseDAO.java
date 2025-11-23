package se.jensen.linkan.chatapp.dao;

import se.jensen.linkan.chatapp.database.DatabaseUtil;
import se.jensen.linkan.chatapp.model.Message;
import se.jensen.linkan.chatapp.model.User;

import java.sql.*;

public class UserDatabaseDAO implements UserDAO {

    @Override
    public User register (User user) {
        String sql = "INSERT INTO users(username, password) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                user.setId(keys.getInt(1));
            }
            return user;

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new RuntimeException("DUPLICATE_USER");
            }
            throw new RuntimeException("Kunde inte spara användaren.", e);
        }
    }

    @Override
    public User login(String username, String password) {

        String sql = """
            SELECT u.id AS uid, u.username, u.password, 
                   m.id AS mid, m.text, m.timestamp, m.user_id
            FROM users u
            LEFT JOIN messages m ON u.id = m.user_id
            WHERE u.username = ? AND u.password = ?
        """;

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            User user = null;

            while (rs.next()) {
                if (user == null) {
                    user = new User(
                            rs.getInt("uid"),
                            rs.getString("username"),
                            rs.getString("password")
                    );
                }

                int msgId = rs.getInt("mid");
                if (msgId > 0) {

                    Message msg = new Message(
                            rs.getInt("user_id"),
                            rs.getString("text"),
                            rs.getTimestamp("timestamp").toLocalDateTime()
                    );
                    user.addMessage(msg);
                }
            }
            return user;

        } catch (SQLException e) {
            throw new RuntimeException("Login with JOIN failed", e);
        }
    }
}
