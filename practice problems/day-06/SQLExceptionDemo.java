import java.sql.*;
import java.util.Scanner;
import java.io.Console;

public class SQLExceptionDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        Console console = System.console();
        String password;

        if (console != null) {

            char[] input = console.readPassword("Enter MySQL password: ");

            if (input == null) {
                return;
            }

            password = new String(input);

        } else {

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter MySQL password: ");
            password = sc.nextLine();
        }

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected!");

            // 1. Successful query

            runSQL(conn, "Successful SELECT",
                    "SELECT * FROM exception_demo");

            // 2. Duplicate primary key

            runSQL(conn, "Duplicate Primary Key",
                    "INSERT INTO exception_demo VALUES " +
                            "(101, 'Amit', 'amit@gmail.com', 21)");

            // 3. Duplicate unique email

            runSQL(conn, "Duplicate Email",
                    "INSERT INTO exception_demo VALUES " +
                            "(102, 'Priya', 'rahul@gmail.com', 22)");

            // 4. Invalid table

            runSQL(conn, "Invalid Table",
                    "SELECT * FROM nonexistent_table_demo");

            // 5. Incorrect SQL syntax

            runSQL(conn, "Invalid SQL Syntax",
                    "SELEC * FROM exception_demo");

            // 6. SQLWarning demonstration

            demonstrateWarning(conn);

            // 7. Chained exceptions

            demonstrateExceptionChain();

            System.out.println(
                    "\nAll demonstrations completed.");

        } catch (SQLException e) {

            System.out.println("Connection or database error:");

            printException(e);
        }
    }

    // Execute an SQL statement and handle its errors

    static void runSQL(Connection conn,
            String title,
            String sql) {

        System.out.println("\n--- " + title + " ---");

        try (Statement stmt = conn.createStatement()) {

            boolean result = stmt.execute(sql);

            if (result) {

                try (ResultSet rs = stmt.getResultSet()) {

                    while (rs.next()) {

                        System.out.println(
                                rs.getInt("id") + " | " +
                                        rs.getString("name") + " | " +
                                        rs.getString("email") + " | " +
                                        rs.getInt("age"));
                    }
                }

            } else {

                System.out.println(
                        stmt.getUpdateCount() +
                                " row(s) affected.");
            }

        } catch (SQLException e) {

            printException(e);

            System.out.println(
                    "Error handled. Program continues.");
        }
    }

    // Display SQLException details

    static void printException(SQLException e) {

        while (e != null) {

            System.out.println(
                    "Error Code: " + e.getErrorCode());

            System.out.println(
                    "SQL State: " + e.getSQLState());

            System.out.println(
                    "Message: " + e.getMessage());

            e = e.getNextException();
        }
    }

    // Generate and retrieve a SQL warning

    static void demonstrateWarning(Connection conn) {

        System.out.println("\n--- SQLWarning Demo ---");

        String sql = "INSERT IGNORE INTO exception_demo VALUES " +
                "(101, 'Duplicate', 'duplicate@gmail.com', 25)";

        try (Statement stmt = conn.createStatement()) {

            int rows = stmt.executeUpdate(sql);

            System.out.println(
                    rows + " row(s) affected.");

            SQLWarning warning = stmt.getWarnings();

            if (warning == null) {

                System.out.println("No JDBC warnings reported.");
            }

            while (warning != null) {

                System.out.println(
                        "Warning Code: " + warning.getErrorCode());

                System.out.println(
                        "SQL State: " + warning.getSQLState());

                System.out.println(
                        "Warning: " + warning.getMessage());

                warning = warning.getNextWarning();
            }

            stmt.clearWarnings();

            System.out.println(
                    "Warnings cleared: " +
                            (stmt.getWarnings() == null));

        } catch (SQLException e) {

            printException(e);
        }
    }

    // Demonstrate a manually constructed exception chain

    static void demonstrateExceptionChain() {

        System.out.println("\n--- Chained Exceptions ---");

        SQLException e1 = new SQLException(
                "First demonstration error", "23000", 1062);

        SQLException e2 = new SQLException(
                "Second demonstration error", "42000", 1064);

        e1.setNextException(e2);

        try {

            throw e1;

        } catch (SQLException e) {

            printException(e);
        }
    }
}