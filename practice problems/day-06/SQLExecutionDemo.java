import java.sql.*;
import java.math.BigDecimal;
import java.util.Scanner;

public class SQLExecutionDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter MySQL password: ");
        String password = sc.nextLine();

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected!");

            // 1. executeUpdate()

            String sql = "INSERT INTO products " +
                    "(name, price, created_date) VALUES (?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, "Keyboard");

                ps.setBigDecimal(2,
                        new BigDecimal("1500.00"));

                ps.setDate(3,
                        Date.valueOf("2026-12-04"));

                int rows = ps.executeUpdate();

                System.out.println("\n--- executeUpdate() ---");

                System.out.println(rows + " row(s) affected");
            }

            // 2. executeQuery()

            try (Statement st = conn.createStatement();

                    ResultSet rs = st.executeQuery(
                            "SELECT * FROM products ORDER BY id")) {

                System.out.println("\n--- executeQuery() ---");

                while (rs.next()) {

                    System.out.println(
                            rs.getInt("id") + " " +
                                    rs.getString("name") + " " +
                                    rs.getBigDecimal("price"));
                }
            }

            // 3. execute()

            try (Statement st = conn.createStatement()) {

                boolean isResultSet = st.execute(
                        "SELECT * FROM products ORDER BY id");

                System.out.println("\n--- execute() ---");

                System.out.println(
                        "Returns: " + isResultSet);

                if (isResultSet) {

                    try (ResultSet rs = st.getResultSet()) {

                        while (rs.next()) {

                            System.out.println(
                                    rs.getInt("id") + " " +
                                            rs.getString("name") + " " +
                                            rs.getBigDecimal("price"));
                        }
                    }

                } else {

                    int count = st.getUpdateCount();

                    System.out.println(
                            count + " row(s) affected");
                }
            }

        } catch (SQLException e) {

            System.out.println("Error Code: " +
                    e.getErrorCode());

            System.out.println("SQL State: " +
                    e.getSQLState());

            System.out.println("Message: " +
                    e.getMessage());
        }
    }
}