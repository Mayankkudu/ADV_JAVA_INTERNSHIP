import java.io.Console;
import java.sql.*;
import java.util.Arrays;
import java.util.Scanner;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/bankdb";
    private static final String USER = "root";
    private final String password;

    public DBConnection(Scanner sc) {
        String pwd = System.getenv("BANK_DB_PASSWORD");
        if (pwd == null || pwd.isEmpty()) {
            Console console = System.console();
            if (console != null) {
                char[] input = console.readPassword("Enter MySQL password: ");
                if (input == null) throw new IllegalArgumentException("Password input cancelled.");
                pwd = new String(input);
                Arrays.fill(input, '\0');
            } else {
                System.out.print("Enter MySQL password (visible): ");
                pwd = sc.nextLine();
            }
        }
        password = pwd;
    }
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, password);
    }
}
