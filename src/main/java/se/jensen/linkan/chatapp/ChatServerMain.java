package se.jensen.linkan.chatapp;

public class ChatServerMain {
    public static void main(String[] args) {
        new ChatServer(5555).start();
    }
}
