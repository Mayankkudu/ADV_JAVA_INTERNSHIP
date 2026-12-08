import java.net.*;
import java.io.*;

public class URLConnectionDemo {
    public static void main(String[] args) {
        try {
            URL url = URI.create("https://example.com").toURL();

            URLConnection con = url.openConnection();

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(con.getInputStream()));

            String line;

            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }

            br.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
