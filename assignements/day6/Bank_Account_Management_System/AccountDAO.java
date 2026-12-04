import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class AccountDAO {
    private final Connection conn;
    private static final String INSERT = "INSERT INTO accounts "
        + "(account_holder,email,balance,account_type,created_date) VALUES (?,?,?,?,?)";
    public AccountDAO(Connection conn) { this.conn = conn; }

    private void bind(PreparedStatement ps, Account a) throws SQLException {
        ps.setString(1, a.getAccountHolder());
        ps.setString(2, a.getEmail());
        ps.setBigDecimal(3, a.getBalance());
        ps.setString(4, a.getAccountType());
        ps.setDate(5, a.getCreatedDate());
    }
    public int createAccount(Account a) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, a);
            if (ps.executeUpdate() != 1) throw new SQLException("Account not inserted.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) throw new SQLException("Generated account ID unavailable.");
                return rs.getInt(1);
            }
        }
    }
    public int[] batchCreateAccounts(List<Account> accounts) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
            for (Account a : accounts) {
                if (a.getBalance().signum() != 0)
                    throw new IllegalArgumentException("Batch accounts must start with zero balance.");
                bind(ps, a);
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            if (counts.length != accounts.size()) throw new SQLException("Incomplete batch results.");
            for (int count : counts) {
                if (count != 1 && count != Statement.SUCCESS_NO_INFO)
                    throw new SQLException("Unexpected batch update count: " + count);
            }
            ps.clearBatch();
            return counts;
        }
    }
    public Account findById(int id) throws SQLException {
        return find(id, false);
    }
    // Lock rows for the duration of the transaction before checking balances.
    public Account lockAccount(int id) throws SQLException {
        return find(id, true);
    }
    private Account find(int id, boolean lock) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id=?" + (lock ? " FOR UPDATE" : "");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }
    private Account map(ResultSet rs) throws SQLException {
        Account a = new Account(rs.getString("account_holder"), rs.getString("email"),
            rs.getBigDecimal("balance"), rs.getString("account_type"), rs.getDate("created_date"));
        a.setAccountId(rs.getInt("account_id"));
        return a;
    }
    public void credit(int id, BigDecimal amount) throws SQLException, BankException {
        Money.validate(amount, false);
        String sql = "UPDATE accounts SET balance=balance+? WHERE account_id=? AND balance<=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount); ps.setInt(2,id);
            ps.setBigDecimal(3, Money.MAX.subtract(amount));
            if (ps.executeUpdate()!=1) throw new BankException("Invalid account or balance limit exceeded.");
        }
    }
    public void debit(int id, BigDecimal amount) throws SQLException, BankException {
        Money.validate(amount, false);
        String sql = "UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1,amount); ps.setInt(2,id); ps.setBigDecimal(3,amount);
            if (ps.executeUpdate()!=1) throw new InsufficientBalanceException("Insufficient balance or invalid account.");
        }
    }
    // Bonus: lock the record, then modify the balance through an updatable ResultSet.
    public void creditUsingResultSet(int id, BigDecimal amount) throws SQLException, BankException {
        Money.validate(amount, false);
        if (lockAccount(id)==null) throw new BankException("Account not found.");
        String sql = "SELECT account_id, balance FROM accounts WHERE account_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE,
                ResultSet.CONCUR_UPDATABLE)) {
            ps.setInt(1,id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.getConcurrency()!=ResultSet.CONCUR_UPDATABLE)
                    throw new SQLException("Driver did not supply an updatable ResultSet.");
                if (!rs.next()) throw new BankException("Account not found.");
                BigDecimal next = rs.getBigDecimal("balance").add(amount);
                if (next.compareTo(Money.MAX)>0) throw new BankException("Balance limit exceeded.");
                rs.updateBigDecimal("balance", next);
                rs.updateRow();
            }
        }
    }
    public void viewAllAccounts() throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT account_id,account_holder,email,balance,account_type,created_date FROM accounts ORDER BY account_id")) {
            TablePrinter.print(rs);
        }
    }
}
