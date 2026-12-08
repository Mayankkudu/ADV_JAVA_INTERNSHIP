import java.net.*;
import java.io.*;

public class TCPClient {

    public static void main(String[] args) {

        try {

            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in));

            System.out.print("Enter Server IP Address: ");
            String serverIP = keyboard.readLine();

            Socket socket = new Socket(serverIP, 5000);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            System.out.print("Enter your name: ");
            String name = keyboard.readLine();

            if (name == null || name.trim().isEmpty()) {
                System.out.println("Name cannot be empty.");
                socket.close();
                return;
            }

            out.println(name);

            System.out.println("--------------------------");
            System.out.println("Connected to Group Chat!");
            System.out.println("Type exit to leave.");
            System.out.println("--------------------------");

            Thread receiver = new Thread(() -> {

                try {

                    String message;

                    while ((message = in.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (Exception e) {

                    if (!socket.isClosed()) {
                        System.out.println("Connection lost.");
                    }

                } finally {
                    try {
                        socket.close();
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }
            });

            receiver.start();

            String message;

            while (!socket.isClosed() &&
                    (message = keyboard.readLine()) != null) {

                out.println(message);

                if (message.equalsIgnoreCase("exit")) {
                    break;
                }
            }

            socket.close();

            System.out.println("Disconnected from chat.");

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}