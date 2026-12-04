import java.sql.*;
import java.math.BigDecimal;

public class TransactionDAO {
    private final Connection conn;
    public TransactionDAO(Connection conn) { this.conn = conn; }
    public void log(int id, String type, BigDecimal amount, String description) throws SQLException {
        String sql = "INSERT INTO transactions (account_id,txn_type,amount,description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,id); ps.setString(2,type); ps.setBigDecimal(3,amount); ps.setString(4,description);
            if (ps.executeUpdate()!=1) throw new SQLException("Transaction history could not be recorded.");
        }
    }
    public void miniStatement(int id) throws SQLException {
        String sql = "SELECT txn_id,txn_type,amount,txn_date,description FROM transactions "
            + "WHERE account_id=? ORDER BY txn_date DESC,txn_id DESC LIMIT 5";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1,id);
            try (ResultSet rs = ps.executeQuery()) { TablePrinter.print(rs); }
        }
    }
}
