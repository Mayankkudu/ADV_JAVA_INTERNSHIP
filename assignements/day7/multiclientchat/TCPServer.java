import java.net.*;
import java.io.*;
import java.util.*;

public class TCPServer {

    static ArrayList<PrintWriter> clients = new ArrayList<>();

    public static void main(String[] args) {

        try {
            ServerSocket server = new ServerSocket(5000);

            System.out.println("Chat Server Started!");
            System.out.println("Server IP: " +
                    InetAddress.getLocalHost().getHostAddress());
            System.out.println("Port: 5000");
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = server.accept();

                System.out.println("New client connected!");

                ClientHandler client = new ClientHandler(socket);

                client.start();
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    static synchronized void broadcast(String message) {

        System.out.println(message);

        for (PrintWriter client : clients) {
            client.println(message);
        }
    }

    static class ClientHandler extends Thread {

        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String name;
        boolean joined = false;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {

            try {

                in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream()));

                out = new PrintWriter(
                        socket.getOutputStream(), true);

                name = in.readLine();

                if (name == null || name.trim().isEmpty()) {
                    return;
                }

                synchronized (TCPServer.class) {
                    clients.add(out);
                    joined = true;
                }

                broadcast(name + " joined the chat.");

                String message;

                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("exit")) {
                        break;
                    }

                    broadcast(name + ": " + message);
                }

            } catch (Exception e) {
                System.out.println(e);

            } finally {

                if (joined) {
                    synchronized (TCPServer.class) {
                        clients.remove(out);
                    }

                    broadcast(name + " left the chat.");
                }

                try {
                    socket.close();
                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        }
    }
}