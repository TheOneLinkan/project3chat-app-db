package se.jensen.linkan.chatapp.dao;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import se.jensen.linkan.chatapp.database.DatabaseUtil;
import se.jensen.linkan.chatapp.model.Message;
import se.jensen.linkan.chatapp.model.User;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

public class UserDatabaseDAOTest {

    private UserDatabaseDAO userDAO;
    private MessageDatabaseDAO messageDAO;

    @BeforeEach
    void setup() throws Exception {
        userDAO = new UserDatabaseDAO();
        messageDAO = new MessageDatabaseDAO();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS messages");
            stmt.execute("DROP TABLE IF EXISTS users");

            stmt.execute("""
                        CREATE TABLE users (
                            id INT AUTO_INCREMENT PRIMARY KEY,
                            username VARCHAR(50) UNIQUE NOT NULL,
                            password VARCHAR(50) NOT NULL 
                        )  
                    """);

            stmt.execute("""
                    CREATE TABLE messages (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        user_id INT NOT NULL,
                        text VARCHAR(255),
                        timestamp DATETIME,
                        FOREIGN KEY (user_id) REFERENCES users(id)
                    )
                    """);
        }
    }

    @DisplayName("Integrationstest: Registrering av användare och lagring/hämtning av meddelanden")
    @Test
    void testUserMessageFlow() {
        // 1. Registrerar användare
        User user = new User("testuser", "hemligt");
        userDAO.register(user);
        Assertions.assertTrue(user.getId() > 0,
                "Efter registrering ska användaren få ett genererat ID från databasen.");

        // 2. Lägger till 2 meddelanden
        messageDAO.saveMessage(new Message(user.getId(), "Testning 1", LocalDateTime.now()));
        messageDAO.saveMessage(new Message(user.getId(), "Testning 2", LocalDateTime.now()));

        // 3. Läser in dem igen
        List<Message> msgs = messageDAO.getMessagesByUserId(user.getId());
        Assertions.assertEquals(2, msgs.size(),
                "Hämtningen ska returnera exakt de två meddelandena som sparats för användaren.");
    }
}
