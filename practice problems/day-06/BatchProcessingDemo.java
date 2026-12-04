import java.sql.*;
import java.util.Arrays;
import java.util.Scanner;

public class BatchProcessingDemo {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter MySQL password: ");
        String password = sc.nextLine();

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected!");

            conn.setAutoCommit(false);

            String sql = "INSERT INTO batch_students " +
                    "(name, email, age) VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                // Student 1

                pstmt.setString(1, "Alice");
                pstmt.setString(2, "alice@mail.com");
                pstmt.setInt(3, 20);

                pstmt.addBatch();

                // Student 2

                pstmt.setString(1, "Bob");
                pstmt.setString(2, "bob@mail.com");
                pstmt.setInt(3, 22);

                pstmt.addBatch();

                // Student 3

                pstmt.setString(1, "Charlie");
                pstmt.setString(2, "charlie@mail.com");
                pstmt.setInt(3, 21);

                pstmt.addBatch();

                // Execute the batch

                int[] results = pstmt.executeBatch();

                conn.commit();

                System.out.println("Batch committed successfully!");

                System.out.println(
                        "Update counts: " + Arrays.toString(results));

                System.out.println(
                        "Executed " + results.length + " commands");

                pstmt.clearBatch();

            } catch (SQLException e) {

                conn.rollback();

                System.out.println("Batch rolled back!");

                System.out.println(e.getMessage());
            }

            conn.setAutoCommit(true);

            // Display records

            try (Statement stmt = conn.createStatement();

                    ResultSet rs = stmt.executeQuery(
                            "SELECT * FROM batch_students ORDER BY id")) {

                System.out.println("\n--- STUDENT RECORDS ---");

                while (rs.next()) {

                    System.out.println(
                            rs.getInt("id") + " | " +
                                    rs.getString("name") + " | " +
                                    rs.getString("email") + " | " +
                                    rs.getInt("age"));
                }
            }

        } catch (SQLException e) {

            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
        }
    }
}