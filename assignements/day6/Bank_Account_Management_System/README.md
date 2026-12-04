# Day 6 – Bank Account Management System (Advanced JDBC)

Console-only educational Java project based on Day 6_JDBC-2.pdf, pages 8–11.

## Requirements
- JDK 21, MySQL server with InnoDB, MySQL Workbench (for setup), PowerShell.
- Existing MySQL Connector/J JAR. The ZIP does NOT contain the third-party driver.
- MySQL running on localhost:3306, user root (local classroom setup). Edit DBConnection.java if your configuration differs. No passwords are stored in the source.

## Setup on Windows
1. Create a new folder `assignements\day6\Bank Account Management System` under ADV_JAVA_INTERNSHIP. Extract all ZIP files directly into it. Keep previous practice/project folders untouched.
2. Open schema.sql in MySQL Workbench and execute all statements. It creates bankdb and two tables without dropping or deleting data. If bankdb already exists, inspect the existing tables first (SHOW CREATE TABLE bankdb.accounts; SHOW CREATE TABLE bankdb.transactions;). Do not replace unrelated tables. Use a fresh separate database name in schema.sql and DBConnection.java if there is a conflict. Both tables must be InnoDB for atomicity.
3. Open PowerShell inside the new project folder. Copy your existing JAR:

```powershell
New-Item -ItemType Directory -Path lib -Force
Copy-Item "..\..\..\practice problems\day-05\lib\mysql-connector-j-26.10.0.jar" ".\lib\"
Get-ChildItem .\lib\*.jar
Get-ChildItem *.java
javac -cp ".;lib/*" -d . *.java
if ($LASTEXITCODE -eq 0) { java -cp ".;lib/*" BankApp }
```

If your driver is stored elsewhere, copy that JAR into lib instead. Run from the project folder. Password is requested once and reused only in memory. If System.console() is unavailable, the shared Scanner reads visible input; don't expose it in screenshots. Optionally set BANK_DB_PASSWORD in the same shell before running. A bad password in that variable takes precedence; remove it with `Remove-Item Env:BANK_DB_PASSWORD` before retrying.

## Menu
1. Create New Account (opening balance may be zero; positive opening deposit is logged)
2. Deposit Money (choose 1 PreparedStatement or 2 Updatable ResultSet bonus)
3. Withdraw Money (insufficient balance business exception)
4. Fund Transfer (atomic debit, credit and both history rows; savepoint before both updates)
5. View Account Details (balance enquiry)
6. View All Accounts (dynamic column headings from ResultSetMetaData)
7. Mini Statement (last five transactions, newest first)
8. Batch Create Accounts (1–100 accounts; zero opening balances; all-or-nothing)
9. Exit

## Architecture
BankApp -> BankService -> AccountDAO / TransactionDAO -> MySQL.
DBConnection supplies JDBC connections. Account is the POJO. Money validates exact decimal input. TablePrinter formats result sets. BankException and InsufficientBalanceException distinguish business errors from SQLExceptions.
Each write operation opens its own connection, disables auto-commit, and shares that connection between both DAOs. On success it commits; on failure it attempts rollback. Transfer locks both existing account rows in ascending ID order, then creates a savepoint before debit and credit. A business failure rolls back to the savepoint and then the whole operation; unexpected SQL errors go directly to full rollback. The savepoint is deliberately included as a teaching feature (full rollback alone suffices for this operation). A commit that cannot be confirmed is reported as uncertain; inspect balances and history before retrying. All account and transaction SQL lives in DAO classes. No authentication or real banking integrations are included.

## Design choices
- Database follows the notes; NOT NULL added to required account and transaction fields; both tables use InnoDB.
- DECIMAL(12,2) and BigDecimal for all amounts; positive transfers/deposits/withdrawals, zero permitted only for opening balance; no more than two decimal places.
- Unique email, positive account IDs, basic email format, Savings or Current account type.
- Batch accounts start at zero, avoiding unlogged opening deposits. Use option 2 afterward to fund any account.
- The optional ResultSet operation is a deposit, rather than arbitrary balance overwrite, so history remains consistent.
- Use a strict SQL mode and compatible existing schema. No DDL is performed inside a transaction.

## Testing
See TEST_CHECKLIST.md and SAMPLE_OUTPUT.txt. Use the IDs actually assigned by MySQL, not assumed IDs. Run only against classroom data. Java source compilation and monetary validation were checked with JDK 21. No live MySQL instance or Connector/J driver was available in the build environment, so live JDBC integration and the optional updatable ResultSet must be verified on your machine. Sample outputs are illustrative, not captured execution screenshots.
