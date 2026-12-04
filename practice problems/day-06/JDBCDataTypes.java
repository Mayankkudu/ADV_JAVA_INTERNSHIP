import java.sql.*;
import java.math.BigDecimal;
import java.util.Scanner;

public class JDBCDataTypes {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/jdbc_day6";
        String user = "root";

        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            String sql = "INSERT INTO products " +
                    "(name, price, created_date) VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, "Laptop");

                pstmt.setBigDecimal(2,
                        new BigDecimal("45999.50"));

                pstmt.setDate(3,
                        java.sql.Date.valueOf("2026-11-25"));

                int rows = pstmt.executeUpdate();

                System.out.println(rows + " row(s) inserted.");
            }

            String selectSQL = "SELECT * FROM products ORDER BY id";

            try (PreparedStatement pstmt = conn.prepareStatement(selectSQL);

                    ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("id");

                    String name = rs.getString("name");

                    BigDecimal price = rs.getBigDecimal("price");

                    java.sql.Date date = rs.getDate("created_date");

                    Timestamp timestamp = rs.getTimestamp("created_at");

                    System.out.println("\nProduct ID: " + id);
                    System.out.println("Name: " + name);
                    System.out.println("Price: " + price);
                    System.out.println("Date: " + date);
                    System.out.println("Timestamp: " + timestamp);
                }
            }

        } catch (SQLException e) {

            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
        }
    }
}