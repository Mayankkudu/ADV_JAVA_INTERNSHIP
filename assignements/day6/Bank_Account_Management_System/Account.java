import java.math.BigDecimal;
import java.sql.Date;

// POJO representing one row in accounts.
public class Account {
    private int accountId;
    private String accountHolder, email, accountType;
    private BigDecimal balance;
    private Date createdDate;

    public Account() { }
    public Account(String holder, String email, BigDecimal balance,
                   String type, Date date) {
        this.accountHolder = holder;
        this.email = email;
        this.balance = balance;
        this.accountType = type;
        this.createdDate = date;
    }
    public int getAccountId() { return accountId; }
    public void setAccountId(int id) { this.accountId = id; }
    public String getAccountHolder() { return accountHolder; }
    public void setAccountHolder(String holder) { this.accountHolder = holder; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String type) { this.accountType = type; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date date) { this.createdDate = date; }
}
