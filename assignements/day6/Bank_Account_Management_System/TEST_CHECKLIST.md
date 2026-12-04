# Manual MySQL integration checklist

Use fresh, unique test email addresses. On a fresh bankdb the first two IDs are normally 1 and 2, but use the IDs displayed at creation. No test requires deleting existing data.

| Test | Input / action | Expected result |
|---|---|---|
| Create A | Rahul, rahul.demo@example.com, Savings, 10000 | Account created; CREDIT opening deposit 10000.00 |
| Create B | Priya, priya.demo@example.com, Current, 5000 | Account created; CREDIT opening deposit 5000.00 |
| Transfer | A to B, 5000 | A=5000, B=10000; two history rows; total=15000 |
| Invalid receiver | A to unused positive ID, 2000 | Rejected, balances and history unchanged |
| Insufficient balance | A to B, 6000 | Rejected, balances and history unchanged |
| Same account | A to A, 100 | Rejected, balances and history unchanged |
| Deposit | A, 1000, method 1 | A=6000; one CREDIT |
| Withdraw | B, 500 | B=9500; one DEBIT |
| ResultSet bonus | A, 250, method 2 | A=6250; one CREDIT, or SQL error and rollback if unsupported |
| Invalid money | -100, 0, 1.001 | Rejected |
| Duplicate email | Create another account using Rahul's email | SQL error, no extra account |
| View all / details | Options 5 and 6 | Correct account details and metadata-based table headings |
| Mini statement | Option 7, valid account | At most five transactions, most recent first |
| Successful batch | Option 8, two unique new accounts | Both created at zero balance |
| Failed batch | Option 8, one fresh email and one existing email | Neither new account created; batch counts and SQL diagnostics printed |
| Exit and reopen | Option 9, then restart | Committed changes persist |

For an optional demonstration of rollback after a successful debit, create a third test account with an opening balance of 9999999999.99, then transfer 1.00 to it from A. The credit would exceed DECIMAL(12,2)'s supported range. Both balances and history must remain unchanged; this exercises rollback to BeforeTransfer and then full rollback. Use only a test account and unique email.

Verification queries (read only):
```sql
SELECT * FROM bankdb.accounts ORDER BY account_id;
SELECT * FROM bankdb.transactions ORDER BY txn_id;
SELECT SUM(balance) FROM bankdb.accounts;
```
For reports, take your own screenshots of menu, successful transfer, rejected transfer, batch creation and mini statement. Do not capture passwords.
