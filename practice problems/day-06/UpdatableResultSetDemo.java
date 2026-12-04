import java.sql.*;
import java.util.Scanner;
import java.io.Console;

public class UpdatableResultSetDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        Console console = System.console();

        String password;

        if (console != null) {
            password = new String(
                    console.readPassword("Enter MySQL password: "));
        } else {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter MySQL password: ");
            password = sc.nextLine();
        }

        try (Connection conn = DriverManager.getConnection(url, user, password);

                Statement stmt = conn.createStatement(
                        ResultSet.TYPE_SCROLL_INSENSITIVE,
                        ResultSet.CONCUR_UPDATABLE);

                ResultSet rs = stmt.executeQuery(
                        "SELECT id, name, marks FROM students ORDER BY id")) {

            System.out.println("Database Connected!");

            // Original records
            System.out.println("\n--- ORIGINAL RECORDS ---");

            displayRecords(rs);

            // 1. UPDATE a record

            rs.beforeFirst();

            while (rs.next()) {

                if (rs.getInt("id") == 101) {

                    rs.updateDouble("marks", 95.5);

                    rs.updateRow();

                    System.out.println("\nRecord Updated!");

                    break;
                }
            }

            // 2. INSERT a new record

            rs.moveToInsertRow();

            rs.updateString("name", "New Student");

            rs.updateDouble("marks", 88.0);

            rs.insertRow();

            rs.moveToCurrentRow();

            System.out.println("\nRecord Inserted!");

            // 3. DELETE a record

            if (rs.absolute(3)) {

                System.out.println(
                        "\nDeleting: " + rs.getString("name"));

                rs.deleteRow();

                System.out.println("Record Deleted!");
            }

            // 4. Cursor navigation

            if (rs.first()) {
                System.out.println(
                        "\nFirst Student: " + rs.getString("name"));
            }

            // 5. Retrieve fresh results

            try (Statement displayStmt = conn.createStatement();

                    ResultSet finalRs = displayStmt.executeQuery(
                            "SELECT id, name, marks FROM students ORDER BY id")) {

                System.out.println("\n--- FINAL RECORDS ---");

                while (finalRs.next()) {

                    System.out.println(
                            finalRs.getInt("id") + " | " +
                                    finalRs.getString("name") + " | " +
                                    finalRs.getDouble("marks"));
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error Code: " + e.getErrorCode());

            System.out.println(
                    "SQL State: " + e.getSQLState());

            System.out.println(
                    "Message: " + e.getMessage());
        }
    }

    static void displayRecords(ResultSet rs)
            throws SQLException {

        rs.beforeFirst();

        while (rs.next()) {

            System.out.println(
                    rs.getInt("id") + " | " +
                            rs.getString("name") + " | " +
                            rs.getDouble("marks"));
        }
    }
}