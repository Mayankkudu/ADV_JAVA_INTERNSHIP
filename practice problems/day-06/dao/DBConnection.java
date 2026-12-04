import java.io.Console;
import java.sql.*;
import java.util.Scanner;

public class DBConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/jdbc_day6";
    private static final String USER = "root";

    public static Connection getConnection(Scanner sc)
            throws SQLException {
        String password = System.getenv("STUDENT_DB_PASSWORD");
        if (password == null || password.isEmpty()) {
            Console console = System.console();
            if (console != null) {
                char[] input = console.readPassword("Enter MySQL password: ");
                if (input == null) {
                    throw new SQLException("Password input cancelled.");
                }
                password = new String(input);
                java.util.Arrays.fill(input, '\0');
            } else {
                System.out.print("Enter MySQL password (visible): ");
                if (!sc.hasNextLine()) {
                    throw new SQLException("Password input cancelled.");
                }
                password = sc.nextLine();
            }
        }
        return DriverManager.getConnection(URL, USER, password);
    }
}
