package se.jensen.linkan.chatapp.dao;

import se.jensen.linkan.chatapp.model.Message;

import java.util.List;

public interface MessageDAO {
    void saveMessage(Message message);

    List<Message> getMessagesByUserId(int userId);
}
