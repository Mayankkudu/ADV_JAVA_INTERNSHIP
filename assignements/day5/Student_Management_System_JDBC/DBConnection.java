import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/student_management_db";
    private static final String USER = "root";
    private static final Console CONSOLE = System.console();
    private static final Scanner INPUT = CONSOLE == null ? new Scanner(System.in) : null;
    private static String cachedPassword;

    // All menu and password input use the same input mechanism.
    public static String readLine(String prompt) {
        if (CONSOLE != null) {
            String line = CONSOLE.readLine("%s", prompt);
            if (line == null) throw new NoSuchElementException();
            return line;
        }
        System.out.print(prompt);
        return INPUT.nextLine();
    }

    private static String resolvePassword() throws SQLException {
        String envPassword = System.getenv("STUDENT_DB_PASSWORD");
        if (envPassword != null) return envPassword;
        if (cachedPassword != null) return cachedPassword;

        if (CONSOLE != null) {
            char[] pwd = CONSOLE.readPassword("Enter MySQL password: ");
            if (pwd == null) throw new SQLException("Password input cancelled.");
            cachedPassword = new String(pwd);
            Arrays.fill(pwd, '\0');
        } else {
            // Some IDE terminals do not expose a Java Console.
            // Scanner input is visible; use the environment variable if preferred.
            try {
                cachedPassword = readLine("Enter MySQL password (visible input): ");
            } catch (NoSuchElementException e) {
                throw new SQLException("Password not provided.", e);
            }
        }
        return cachedPassword;
    }

    public static Connection getConnection() throws SQLException {
        String password = resolvePassword();
        try {
            return DriverManager.getConnection(URL, USER, password);
        } catch (SQLException e) {
            cachedPassword = null;
            throw e;
        }
    }

    // Standalone connection test.
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Database Connected Successfully!");
            System.out.println("Database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
