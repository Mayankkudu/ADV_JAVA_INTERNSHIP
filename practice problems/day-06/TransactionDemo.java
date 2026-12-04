import java.sql.*;
import java.math.BigDecimal;
import java.util.Scanner;
import java.io.Console;

public class TransactionDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        Console console = System.console();
        String password;

        if (console != null) {

            char[] input =
                console.readPassword("Enter MySQL password: ");

            if (input == null) {
                return;
            }

            password = new String(input);

        } else {

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter MySQL password: ");
            password = sc.nextLine();
        }

        try (Connection conn =
                DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected!");

            System.out.println("Auto-commit: "
                + conn.getAutoCommit());

            System.out.println("\n--- INITIAL BALANCES ---");
            displayAccounts(conn);

            // Enable manual transaction management

            conn.setAutoCommit(false);

            // DEMO 1: Successful fund transfer

            System.out.println("\n--- SUCCESSFUL TRANSFER ---");

            transferMoney(conn, 1, 2,
                new BigDecimal("5000.00"));

            displayAccounts(conn);

            // DEMO 2: Failed fund transfer

            System.out.println("\n--- FAILED TRANSFER ---");

            transferMoney(conn, 1, 999,
                new BigDecimal("2000.00"));

            displayAccounts(conn);

            // DEMO 3: Savepoint demonstration

            System.out.println("\n--- SAVEPOINT DEMO ---");

            savepointDemo(conn);

            displayAccounts(conn);

            // End the final read transaction

            conn.commit();

            // Restore automatic transaction management

            conn.setAutoCommit(true);

            System.out.println("\nAll demonstrations completed.");

        } catch (SQLException e) {

            printSQLException(e);
        }
    }

    // Transfer money between two accounts

    static void transferMoney(Connection conn,
                              int sender,
                              int receiver,
                              BigDecimal amount)
            throws SQLException {

        try {

            if (sender == receiver) {
                throw new IllegalStateException(
                    "Sender and receiver cannot be the same."
                );
            }

            debit(conn, sender, amount);

            System.out.println(
                amount + " debited from account " + sender
            );

            credit(conn, receiver, amount);

            System.out.println(
                amount + " credited to account " + receiver
            );

            conn.commit();

            System.out.println("Transaction committed!");

        } catch (SQLException | IllegalStateException e) {

            conn.rollback();

            System.out.println("Transaction rolled back!");

            if (e instanceof SQLException) {

                printSQLException((SQLException) e);

            } else {

                System.out.println(e.getMessage());
            }
        }
    }

    // Debit money with balance validation

    static void debit(Connection conn,
                      int id,
                      BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        String sql = "UPDATE transaction_accounts " +
            "SET balance = balance - ? " +
            "WHERE id = ? AND balance >= ?";

        try (PreparedStatement ps =
                conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, id);
            ps.setBigDecimal(3, amount);

            int rows = ps.executeUpdate();

            if (rows != 1) {

                throw new IllegalStateException(
                    "Invalid sender or insufficient balance."
                );
            }
        }
    }

    // Credit money to an account

    static void credit(Connection conn,
                       int id,
                       BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        String sql = "UPDATE transaction_accounts " +
            "SET balance = balance + ? WHERE id = ?";

        try (PreparedStatement ps =
                conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows != 1) {

                throw new IllegalStateException(
                    "Receiver account does not exist."
                );
            }
        }
    }

    // Savepoint and partial rollback

    static void savepointDemo(Connection conn)
            throws SQLException {

        try {

            // Operation 1: Deposit money

            credit(conn, 1, new BigDecimal("1000.00"));

            System.out.println(
                "1000.00 deposited into account 1."
            );

            // Create a savepoint after deposit

            Savepoint sp =
                conn.setSavepoint("AfterDeposit");

            System.out.println("Savepoint created!");

            try {

                // Operation 2: Attempt a transfer

                debit(conn, 1,
                    new BigDecimal("500.00"));

                credit(conn, 999,
                    new BigDecimal("500.00"));

            } catch (IllegalStateException e) {

                // Undo only operations after savepoint

                conn.rollback(sp);

                System.out.println(e.getMessage());

                System.out.println(
                    "Rolled back to AfterDeposit."
                );
            }

            // Remove the savepoint

            conn.releaseSavepoint(sp);

            System.out.println("Savepoint released!");

            // Preserve the successful deposit

            conn.commit();

            System.out.println(
                "Remaining transaction committed!"
            );

        } catch (SQLException | IllegalStateException e) {

            conn.rollback();

            System.out.println(
                "Entire transaction rolled back."
            );

            if (e instanceof SQLException) {

                printSQLException((SQLException) e);

            } else {

                System.out.println(e.getMessage());
            }
        }
    }

    // Validate the transaction amount

    static void validateAmount(BigDecimal amount) {

        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0 ||
            amount.stripTrailingZeros().scale() > 2) {

            throw new IllegalStateException(
                "Amount must be positive with at most 2 decimal places."
            );
        }
    }

    // Display all account balances

    static void displayAccounts(Connection conn)
            throws SQLException {

        String sql =
            "SELECT * FROM transaction_accounts ORDER BY id";

        try (Statement stmt = conn.createStatement();

             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                System.out.println(
                    rs.getInt("id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getBigDecimal("balance")
                );
            }
        }
    }

    // Display SQL exception details

    static void printSQLException(SQLException e) {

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
}