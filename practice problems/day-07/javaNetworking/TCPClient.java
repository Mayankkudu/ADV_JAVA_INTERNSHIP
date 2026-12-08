import java.net.*;
import java.io.*;

public class TCPClient {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 5000);

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            out.println("Hello Server!");

            String response = in.readLine();

            System.out.println("Server says: " + response);

            socket.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

