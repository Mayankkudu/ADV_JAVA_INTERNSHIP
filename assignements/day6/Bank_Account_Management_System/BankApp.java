import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class BankApp {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            DBConnection db = new DBConnection(sc);
            try (Connection conn = db.getConnection()) {
                System.out.println("Database Connected Successfully! Database: " + conn.getCatalog());
            }
            BankService bank = new BankService(db);
            while (true) {
                menu();
                if (!sc.hasNextLine()) break;
                String choice = sc.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> {
                            Account a = readAccount(sc, false);
                            int id = bank.create(a);
                            System.out.println("Account created successfully! Account ID: " + id);
                        }
                        case "2" -> {
                            int id = readId(sc,"Account ID: ");
                            BigDecimal amount = readAmount(sc,"Deposit amount: ",false);
                            String mode = read(sc,"Method (1=PreparedStatement, 2=Updatable ResultSet): ");
                            if (!mode.equals("1") && !mode.equals("2")) throw new IllegalArgumentException("Choose method 1 or 2.");
                            bank.deposit(id,amount,mode.equals("2"));
                            System.out.println("Deposit committed successfully!");
                        }
                        case "3" -> {
                            int id = readId(sc,"Account ID: ");
                            BigDecimal amount = readAmount(sc,"Withdrawal amount: ",false);
                            bank.withdraw(id,amount);
                            System.out.println("Withdrawal committed successfully!");
                        }
                        case "4" -> {
                            int sender = readId(sc,"Sender account ID: ");
                            int receiver = readId(sc,"Receiver account ID: ");
                            BigDecimal amount = readAmount(sc,"Transfer amount: ",false);
                            bank.transfer(sender,receiver,amount);
                            System.out.println("Fund transfer committed successfully!");
                        }
                        case "5" -> printAccount(bank.details(readId(sc,"Account ID: ")));
                        case "6" -> bank.viewAll();
                        case "7" -> bank.miniStatement(readId(sc,"Account ID: "));
                        case "8" -> {
                            int n = readId(sc,"Number of new accounts (1-100): ");
                            if (n>100) throw new IllegalArgumentException("Maximum 100 accounts per batch.");
                            List<Account> list = new ArrayList<>();
                            System.out.println("Batch accounts start with zero balance.");
                            for(int i=0;i<n;i++) {
                                System.out.println("\nAccount " + (i+1) + " of " + n);
                                list.add(readAccount(sc,true));
                            }
                            int[] counts = bank.batchCreate(list);
                            System.out.println("Batch committed! Accounts created: " + counts.length);
                            System.out.println("Update counts: " + Arrays.toString(counts));
                        }
                        case "9" -> { System.out.println("Thank you for using the Bank Account Management System!"); return; }
                        default -> System.out.println("Invalid choice. Enter 1-9.");
                    }
                } catch (BatchUpdateException e) {
                    System.out.println("Batch failed. Update counts: " + Arrays.toString(e.getUpdateCounts()));
                    printSQL(e);
                } catch (SQLException e) {
                    printSQL(e);
                } catch (BankException | IllegalArgumentException e) {
                    System.out.println("Operation rejected: " + e.getMessage());
                    printSuppressed(e);
                } catch (NoSuchElementException e) {
                    System.out.println("Input ended. Exiting.");
                    return;
                }
            }
        } catch (SQLException e) { printSQL(e); }
        catch (IllegalArgumentException | NoSuchElementException e) { System.out.println("Startup stopped: " + e.getMessage()); }
    }
    private static void menu() {
        System.out.println("\n===== Bank Account Management System =====");
        System.out.println("1. Create New Account\n2. Deposit Money\n3. Withdraw Money\n4. Fund Transfer\n5. View Account Details\n6. View All Accounts\n7. Mini Statement\n8. Batch Create Accounts\n9. Exit");
        System.out.print("Enter choice: ");
    }
    private static String read(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
    private static int readId(Scanner sc, String prompt) {
        int id;
        try { id = Integer.parseInt(read(sc,prompt)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a valid positive integer."); }
        if (id<=0) throw new IllegalArgumentException("Enter a positive integer.");
        return id;
    }
    private static BigDecimal readAmount(Scanner sc,String prompt,boolean zero) {
        return Money.parse(read(sc,prompt),zero);
    }
    private static Account readAccount(Scanner sc,boolean batch) {
        String name=read(sc,"Account holder: ");
        String email=read(sc,"Email: ");
        String type=read(sc,"Account type (1=Savings, 2=Current): ");
        if(name.isBlank() || name.length()>100) throw new IllegalArgumentException("Name must contain 1-100 characters.");
        if(email.length()>100 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Enter a valid email.");
        if(type.equals("1")) type="Savings";
        else if(type.equals("2")) type="Current";
        else throw new IllegalArgumentException("Choose Savings (1) or Current (2).");
        BigDecimal initial=batch?Money.ZERO:readAmount(sc,"Opening balance (0 allowed): ",true);
        return new Account(name,email,initial,type,java.sql.Date.valueOf(LocalDate.now()));
    }
    private static void printAccount(Account a) {
        System.out.printf("Account ID: %d%nHolder: %s%nEmail: %s%nBalance: %s%nType: %s%nCreated date: %s%n",
            a.getAccountId(),a.getAccountHolder(),a.getEmail(),a.getBalance().toPlainString(),a.getAccountType(),a.getCreatedDate());
    }
    private static void printSQL(SQLException e) {
        System.out.println("Database error:");
        for(SQLException next=e; next!=null; next=next.getNextException()) {
            System.out.println("Error Code: " + next.getErrorCode());
            System.out.println("SQL State: " + next.getSQLState());
            System.out.println("Message: " + next.getMessage());
            printSuppressed(next);
        }
    }
    private static void printSuppressed(Throwable e) {
        for(Throwable suppressed:e.getSuppressed()) {
            System.out.println("Additional database/cleanup error: " + suppressed.getMessage());
            System.out.println("Check balances and history before retrying.");
        }
    }
}
