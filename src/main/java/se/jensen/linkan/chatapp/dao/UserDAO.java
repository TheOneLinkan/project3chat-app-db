package se.jensen.linkan.chatapp.dao;

import se.jensen.linkan.chatapp.model.User;

public interface UserDAO {
    User login(String username, String password);

    User register(User user);
}
