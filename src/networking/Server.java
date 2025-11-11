package networking;

import model.Message;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final int PORT = 5000;
    private static Map<Integer, ClientHandler> clients = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private int userId;
        private ObjectOutputStream out;
        private ObjectInputStream in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());

                userId = in.readInt();
                clients.put(userId, this);

                while (true) {
                    Message msg = (Message) in.readObject();
                    ClientHandler receiver = clients.get(msg.getReceiverId());
                    if (receiver != null) {
                        receiver.sendMessage(msg);
                    } else {
                        System.out.println("User " + msg.getReceiverId() + " not connected.");
                    }
                }
            } catch (Exception e) {
                System.out.println("User disconnected: " + userId);
            } finally {
                clients.remove(userId);
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }

        public void sendMessage(Message msg) throws IOException {
            out.writeObject(msg);
            out.flush();
        }
    }
}
