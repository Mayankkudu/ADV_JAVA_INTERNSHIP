import java.net.*;

public class URLDemo {
    public static void main(String[] args) {
        try {
            URL url = URI.create("https://www.google.com/search?q=java").toURL();

            System.out.println("Protocol: " + url.getProtocol());
            System.out.println("Host: " + url.getHost());
            System.out.println("Path: " + url.getPath());
            System.out.println("File: " + url.getFile());
            System.out.println("Port: " + url.getPort());

        } catch (MalformedURLException e) {
            System.out.println(e);
        }
    }
}
