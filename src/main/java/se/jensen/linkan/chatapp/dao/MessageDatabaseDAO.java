package se.jensen.linkan.chatapp.dao;

import se.jensen.linkan.chatapp.database.DatabaseUtil;
import se.jensen.linkan.chatapp.model.Message;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {

    @Override
    public void saveMessage(Message message) {
        String sql = "INSERT INTO messages (user_id, text, timestamp) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, message.getUserId());
            ps.setString(2, message.getText());
            ps.setTimestamp(3, Timestamp.valueOf(message.getTimestamp()));

            ps.executeUpdate();

        } catch (SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Message> getMessagesByUserId(int userId) {
        List<Message> result = new ArrayList<>();
        String sql = "SELECT * FROM messages WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()){
                Message msg = new Message(
                        rs.getInt("user_id"),
                        rs.getString("text"),
                        rs.getTimestamp("timestamp").toLocalDateTime()
                );
                result.add(msg);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return result;
    }
}
