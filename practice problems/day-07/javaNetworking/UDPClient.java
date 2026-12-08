import java.net.*;

public class UDPClient {
    public static void main(String[] args) {
        try {
            DatagramSocket ds = new DatagramSocket();

            String message = "Hello Server!";
            byte[] sendData = message.getBytes();

            InetAddress ip = InetAddress.getByName("localhost");

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData,
                    sendData.length,
                    ip,
                    6000);

            ds.send(sendPacket);

            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(
                    receiveData, receiveData.length);

            ds.receive(receivePacket);

            String response = new String(
                    receivePacket.getData(),
                    0,
                    receivePacket.getLength());

            System.out.println("Server says: " + response);

            ds.close();
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
