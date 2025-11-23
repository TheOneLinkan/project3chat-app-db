package se.jensen.linkan.chatapp;

import se.jensen.linkan.chatapp.dao.MessageDAO;
import se.jensen.linkan.chatapp.dao.MessageDatabaseDAO;
import se.jensen.linkan.chatapp.dao.UserDAO;
import se.jensen.linkan.chatapp.dao.UserDatabaseDAO;
import se.jensen.linkan.chatapp.model.Message;
import se.jensen.linkan.chatapp.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter out;
    private User user;

    private final UserDAO userDAO = new UserDatabaseDAO();
    private final MessageDAO messageDAO = new MessageDatabaseDAO();

    ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            this.out = writer;

            writer.println("Välkommen! Har du redan ett konto? (ja/nej)");
            String answer = in.readLine();

            // AUTENTISERING (Logga in eller Registrera)

            if ("ja".equalsIgnoreCase(answer)) {
                // === LOGGA IN ===
                writer.println("Ange användarnamn:");
                String username = in.readLine();
                writer.println("Ange lösenord:");
                String password = in.readLine();

                user = userDAO.login(username, password);

                if (user == null) {
                    writer.println("Fel användarnamn eller lösenord.");
                    writer.println("Kopplar ner...");
                    return; // Avsluta tråden om inloggning misslyckades
                }

            } else {
                // REGISTRERA (med loop vid dubblett)
                while (user == null) {
                    writer.println("Skapa nytt konto. Ange användarnamn (eller 'quit' för att avbryta):");
                    String username = in.readLine();

                    if (username == null || "quit".equalsIgnoreCase(username)) {
                        return;
                    }

                    writer.println("Ange lösenord:");
                    String password = in.readLine();

                    try {
                        user = userDAO.register(new User(username, password));
                        writer.println("Konto skapat. Välkommen, " + user.getUsername() + "!");
                    } catch (RuntimeException e) {
                        if ("DUPLICATE_USER".equals(e.getMessage())) {
                            writer.println("FEL: Användarnamnet '" + username + "' finns redan.");
                            writer.println("Försök igen med ett annat namn.\n");
                            // Loopen fortsätter eftersom user fortfarande är null
                        } else {
                            // Om det är ett annat fel (t.ex. databasen nere), kasta vidare
                            throw e;
                        }
                    }
                }
            }


            if (user != null) {
                writer.println("--------------------------------------------------");
                writer.println("Du är inloggad som: " + user.getUsername());
                writer.println("Skriv /mymsgs för historik eller /quit för att avsluta.");
                writer.println("--------------------------------------------------");

                System.out.println(user.getUsername() + " anslöt till chatten.");

                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equalsIgnoreCase("/quit")) {
                        break;
                    } else if (message.equalsIgnoreCase("/mymsgs")) {
                        // Hämta meddelanden för denna användare
                        List<Message> messages = messageDAO.getMessagesByUserId(user.getId());
                        if (messages.isEmpty()) {
                            out.println("Inga sparade meddelanden.");
                        } else {
                            out.println("--- Dina meddelanden ---");
                            for (Message m : messages) {
                                out.println("[" + m.getTimestamp() + "] " + m.getText());
                            }
                        }
                    } else {
                        // Broadcasta till andra
                        server.broadcast(message, this);
                        // Spara i databasen
                        messageDAO.saveMessage(new Message(user.getId(), message, LocalDateTime.now()));
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Klient kopplade ifrån eller fel uppstod: " + e.getMessage());
        } finally {
            // Städning
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    void sendMessage(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }
}
