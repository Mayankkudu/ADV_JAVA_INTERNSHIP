import java.sql.*;
import java.util.Arrays;
import java.util.Scanner;

public class BatchRollbackDemo {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter MySQL password: ");
        String password = sc.nextLine();

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/jdbc_day6",
                "root", password)) {

            conn.setAutoCommit(false);

            String sql = "INSERT INTO batch_students " +
                    "(name, email, age) VALUES (?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                // Valid record

                ps.setString(1, "David");
                ps.setString(2, "david@mail.com");
                ps.setInt(3, 23);
                ps.addBatch();

                // Duplicate email

                ps.setString(1, "Duplicate");
                ps.setString(2, "alice@mail.com");
                ps.setInt(3, 20);
                ps.addBatch();

                // Valid record

                ps.setString(1, "Emma");
                ps.setString(2, "emma@mail.com");
                ps.setInt(3, 22);
                ps.addBatch();

                int[] results = ps.executeBatch();

                conn.commit();

                System.out.println(
                        Arrays.toString(results));

                System.out.println("Batch committed!");

            } catch (BatchUpdateException e) {

                System.out.println("Batch execution failed!");

                System.out.println(
                        "Update Counts: " +
                                Arrays.toString(e.getUpdateCounts()));

                System.out.println(
                        "Error Code: " + e.getErrorCode());

                System.out.println(
                        "SQL State: " + e.getSQLState());

                System.out.println(
                        "Message: " + e.getMessage());

                conn.rollback();

                System.out.println("Entire batch rolled back!");

            } catch (SQLException e) {

                conn.rollback();

                System.out.println(e.getMessage());
            }

            conn.setAutoCommit(true);

        } catch (SQLException e) {

            System.out.println(e.getMessage());
        }
    }
}