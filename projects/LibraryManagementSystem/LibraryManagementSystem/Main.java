import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    private static String text(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int number(String prompt) {
        return Integer.parseInt(text(prompt));
    }

    private static void menu() {
        System.out.println("\n===== LIBRARY MANAGEMENT =====");
        System.out.println("1. Add Book\n2. Remove Book\n3. View Books");
        System.out.println("4. Register Member\n5. View Members\n6. Issue Book");
        System.out.println("7. Return Book\n8. Search Books\n9. Sort Books");
        System.out.println("10. Reports\n11. Waiting List\n12. Recent Activities");
        System.out.println("13. Traverse Books\n14. View Categories\n15. Find Book by ID");
        System.out.println("16. Export Report\n0. Save and Exit");
    }

    public static void main(String[] args) {
        Library library;
        try {
            library = FileManager.loadLibrary();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cannot load library; existing file not overwritten: " + e.getMessage());
            return;
        }
        while (true) {
            menu();
            try {
                int choice = number("Enter choice: ");
                switch (choice) {
                    case 1: {
                        int id = number("Book ID: ");
                        String title = text("Title: ");
                        String author = text("Author: ");
                        String category = text("Category: ");
                        double price = Double.parseDouble(text("Price: "));
                        if (id <= 0 || title.isEmpty() || author.isEmpty() || category.isEmpty()
                                || !Double.isFinite(price) || price < 0) {
                            System.out.println("Invalid book details!");
                            break;
                        }
                        library.addBook(new Book(id, title, author, category, price));
                        break;
                    }
                    case 2: library.removeBook(number("Book ID: ")); break;
                    case 3: library.viewBooks(); break;
                    case 4: {
                        int id = number("Member ID: ");
                        String name = text("Name: ");
                        if (id <= 0 || name.isEmpty()) {
                            System.out.println("Invalid member details!");
                            break;
                        }
                        library.addMember(new Member(id, name));
                        break;
                    }
                    case 5: library.viewMembers(); break;
                    case 6: library.issueBook(number("Book ID: "), number("Member ID: ")); break;
                    case 7: library.returnBook(number("Book ID: "), number("Member ID: ")); break;
                    case 8: {
                        int field = number("1. Title  2. Author  3. Category: ");
                        library.searchBooks(field, text("Keyword: "));
                        break;
                    }
                    case 9: library.sortBooks(number("1. ID  2. Title  3. Author  4. Price (high to low): ")); break;
                    case 10: library.reports(); break;
                    case 11: library.viewWaitingList(number("Book ID: ")); break;
                    case 12: library.viewActivities(); break;
                    case 13: library.traverseBooks(); break;
                    case 14: library.viewCategories(); break;
                    case 15: library.findBook(number("Book ID: ")); break;
                    case 16:
                        FileManager.exportReport(library);
                        System.out.println("Report exported to report.txt");
                        break;
                    case 0:
                        FileManager.saveLibrary(library);
                        System.out.println("Library saved. Thank you!");
                        sc.close();
                        return;
                    default: System.out.println("Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input!");
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                try {
                    FileManager.saveLibrary(library);
                    System.out.println("Input ended. Library saved.");
                } catch (IOException error) {
                    System.out.println("Could not save: " + error.getMessage());
                }
                sc.close();
                return;
            }
        }
    }
}
