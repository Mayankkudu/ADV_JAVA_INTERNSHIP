import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

// Coordinates the DAOs. Both DAOs use the same connection for each transaction.
public class BankService {
    private final DBConnection db;
    public BankService(DBConnection db) { this.db = db; }

    @FunctionalInterface
    private interface Work<T> {
        T run(Connection conn, AccountDAO accounts, TransactionDAO history)
            throws SQLException, BankException;
    }

    private <T> T inTransaction(Work<T> work) throws SQLException, BankException {
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            T result;
            try {
                result = work.run(conn, new AccountDAO(conn), new TransactionDAO(conn));
            } catch (SQLException | BankException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
            try {
                conn.commit();
            } catch (SQLException e) {
                SQLException uncertain = new SQLException(
                    "Commit could not be confirmed. Check account balances and history before retrying. " + e.getMessage(),
                    e.getSQLState(), e.getErrorCode(), e);
                uncertain.setNextException(e);
                rollback(conn, uncertain);
                throw uncertain;
            }
            // Connection is closed rather than reused; no implicit commit by restoring auto-commit.
            return result;
        }
    }
    private static void rollback(Connection conn, Throwable original) {
        try { conn.rollback(); }
        catch (SQLException failure) { original.addSuppressed(failure); }
    }
    private static Account require(Account a) throws BankException {
        if (a==null) throw new BankException("Account not found.");
        return a;
    }
    public int create(Account a) throws SQLException, BankException {
        Money.validate(a.getBalance(), true);
        return inTransaction((conn, accounts, history) -> {
            int id = accounts.createAccount(a);
            if (a.getBalance().signum()>0)
                history.log(id,"CREDIT",a.getBalance(),"Opening deposit");
            return id;
        });
    }
    public void deposit(int id, BigDecimal amount, boolean resultSetMode) throws SQLException, BankException {
        Money.validate(amount, false);
        inTransaction((conn, accounts, history) -> {
            if (resultSetMode) accounts.creditUsingResultSet(id, amount);
            else {
                require(accounts.lockAccount(id));
                accounts.credit(id, amount);
            }
            history.log(id,"CREDIT",amount,resultSetMode?"Deposit via updatable ResultSet":"Cash deposit");
            return null;
        });
    }
    public void withdraw(int id, BigDecimal amount) throws SQLException, BankException {
        Money.validate(amount, false);
        inTransaction((conn, accounts, history) -> {
            require(accounts.lockAccount(id));
            accounts.debit(id, amount);
            history.log(id,"DEBIT",amount,"Cash withdrawal");
            return null;
        });
    }
    public void transfer(int sender, int receiver, BigDecimal amount) throws SQLException, BankException {
        Money.validate(amount, false);
        if (sender==receiver) throw new BankException("Sender and receiver must be different.");
        inTransaction((conn, accounts, history) -> {
            // Acquire locks in ascending ID order to reduce deadlock risk.
            require(accounts.lockAccount(Math.min(sender,receiver)));
            require(accounts.lockAccount(Math.max(sender,receiver)));
            // Savepoint before BOTH transfer updates; never preserve a debit alone.
            Savepoint sp = conn.setSavepoint("BeforeTransfer");
            try {
                accounts.debit(sender,amount);
                accounts.credit(receiver,amount);
                history.log(sender,"DEBIT",amount,"Transfer to account " + receiver);
                history.log(receiver,"CREDIT",amount,"Transfer from account " + sender);
                conn.releaseSavepoint(sp);
            } catch (BankException e) {
                // Teaching example of partial rollback. Outer transaction also rolls back.
                try { conn.rollback(sp); }
                catch (SQLException failure) { e.addSuppressed(failure); }
                throw e;
            }
            // Unexpected SQL errors go straight to full rollback in inTransaction().
            return null;
        });
    }
    public int[] batchCreate(List<Account> batch) throws SQLException, BankException {
        return inTransaction((conn, accounts, history) -> accounts.batchCreateAccounts(batch));
    }
    public Account details(int id) throws SQLException, BankException {
        try (Connection conn = db.getConnection()) {
            return require(new AccountDAO(conn).findById(id));
        }
    }
    public void viewAll() throws SQLException {
        try (Connection conn = db.getConnection()) { new AccountDAO(conn).viewAllAccounts(); }
    }
    public void miniStatement(int id) throws SQLException, BankException {
        try (Connection conn = db.getConnection()) {
            require(new AccountDAO(conn).findById(id));
            new TransactionDAO(conn).miniStatement(id);
        }
    }
}
