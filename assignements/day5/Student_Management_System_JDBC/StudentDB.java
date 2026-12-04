import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class StudentDB {
    private static final String SELECT_COLUMNS =
            "SELECT id, name, email, age, course, marks FROM students";

    public static void main(String[] args) {
        // Check connectivity before displaying the menu.
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Database Connected Successfully!");
            System.out.println("Database: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return;
        }

        try {
            while (true) {
                showMenu();
                int choice = readInt("Enter your choice: ", 1, 7);

                try {
                    switch (choice) {
                        case 1 -> addStudent();
                        case 2 -> viewStudents();
                        case 3 -> searchStudent();
                        case 4 -> updateStudent();
                        case 5 -> deleteStudent();
                        case 6 -> displayMetadata();
                        case 7 -> {
                            System.out.println("Thank you! Exiting Student Management System.");
                            return;
                        }
                    }
                } catch (SQLIntegrityConstraintViolationException e) {
                    System.out.println("Operation rejected. Check for duplicate email or other constraints.");
                    System.out.println("Details: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Exiting Student Management System.");
        }
    }

    private static void showMenu() {
        System.out.println("\n========================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Add New Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID or Name");
        System.out.println("4. Update Student Details");
        System.out.println("5. Delete Student");
        System.out.println("6. Display Table Metadata");
        System.out.println("7. Exit");
        System.out.println("========================================");
    }

    // OPTION 1: INSERT
    private static void addStudent() throws SQLException {
        System.out.println("\n--- Add New Student ---");
        String name = readText("Enter name: ", 100);
        String email = readEmail();
        int age = readInt("Enter age: ", 1, Integer.MAX_VALUE);
        String course = readText("Enter course: ", 50);
        double marks = readMarks();

        String sql = "INSERT INTO students (name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Student Added Successfully!");
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        System.out.println("Generated Student ID: " + keys.getInt(1));
                    }
                }
            } else {
                System.out.println("No student added.");
            }
        }
    }

    // OPTION 2: SELECT all rows
    private static void viewStudents() throws SQLException {
        System.out.println("\n--- All Students ---");
        String sql = SELECT_COLUMNS + " ORDER BY id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            printResults(rs);
        }
    }

    // OPTION 3: Search by ID or partial name
    private static void searchStudent() throws SQLException {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");
        int choice = readInt("Enter search option: ", 1, 2);

        // LOCATE searches for a literal substring (no wildcard interpretation).
        String sql = SELECT_COLUMNS + (choice == 1
                ? " WHERE id = ?" : " WHERE LOCATE(?, name) > 0") + " ORDER BY id";
        int id = 0;
        String name = null;
        if (choice == 1) {
            id = readInt("Enter student ID: ", 1, Integer.MAX_VALUE);
        } else {
            name = readText("Enter student name or part of name: ", 100);
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (choice == 1) ps.setInt(1, id);
            else ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                printResults(rs);
            }
        }
    }

    // OPTION 4: UPDATE an existing student's details
    private static void updateStudent() throws SQLException {
        System.out.println("\n--- Update Student ---");
        int id = readInt("Enter student ID: ", 1, Integer.MAX_VALUE);
        if (!showStudentById(id)) return;

        System.out.println("Enter the new details (re-enter any values you want to keep).");
        String name = readText("Enter name: ", 100);
        String email = readEmail();
        int age = readInt("Enter age: ", 1, Integer.MAX_VALUE);
        String course = readText("Enter course: ", 50);
        double marks = readMarks();

        String sql = "UPDATE students SET name=?, email=?, age=?, course=?, marks=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);
            ps.setInt(6, id);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student Update Successful!"
                    : "No rows updated (student missing or values unchanged).");
        }
    }

    // OPTION 5: DELETE with confirmation
    private static void deleteStudent() throws SQLException {
        System.out.println("\n--- Delete Student ---");
        int id = readInt("Enter student ID: ", 1, Integer.MAX_VALUE);
        if (!showStudentById(id)) return;

        String confirm = DBConnection.readLine("Delete this student? (y/n): ").trim();
        if (!confirm.equalsIgnoreCase("y") && !confirm.equalsIgnoreCase("yes")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String sql = "DELETE FROM students WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Student Deleted Successfully!" : "Student Not Found!");
        }
    }

    // OPTION 6: Display column names and SQL data types
    private static void displayMetadata() throws SQLException {
        System.out.println("\n--- Table Metadata ---");
        String sql = "SELECT * FROM students LIMIT 0";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData md = rs.getMetaData();
            int count = md.getColumnCount();
            System.out.println("Total columns: " + count);
            System.out.printf("%-5s %-20s %-15s %-15s%n", "No.", "Column", "SQL Type", "Auto Increment");
            for (int i = 1; i <= count; i++) {
                System.out.printf("%-5d %-20s %-15s %-15s%n", i,
                        md.getColumnName(i), md.getColumnTypeName(i),
                        md.isAutoIncrement(i) ? "Yes" : "No");
            }
        }
    }

    // Reusable ID lookup used before UPDATE and DELETE.
    private static boolean showStudentById(int id) throws SQLException {
        String sql = SELECT_COLUMNS + " WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return printResults(rs) > 0;
            }
        }
    }

    // Dynamic headers and column widths using ResultSetMetaData.
    private static int printResults(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int count = md.getColumnCount();
        String[] headers = new String[count];
        int[] widths = new int[count];
        List<String[]> data = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            headers[i] = md.getColumnLabel(i + 1);
            widths[i] = headers[i].length();
        }

        while (rs.next()) {
            String[] row = new String[count];
            for (int i = 0; i < count; i++) {
                String value = rs.getString(i + 1);
                row[i] = value == null ? "NULL" : value;
                widths[i] = Math.max(widths[i], row[i].length());
            }
            data.add(row);
        }

        if (data.isEmpty()) {
            System.out.println("No student records found.");
            return 0;
        }

        printRow(headers, widths);
        for (int width : widths) System.out.print("-".repeat(width) + "  ");
        System.out.println();
        for (String[] row : data) printRow(row, widths);
        System.out.println("Total records: " + data.size());
        return data.size();
    }

    private static void printRow(String[] row, int[] widths) {
        for (int i = 0; i < row.length; i++) {
            System.out.printf("%-" + widths[i] + "s  ", row[i]);
        }
        System.out.println();
    }

    // INPUT VALIDATION: one shared input mechanism in DBConnection.
    private static String readText(String prompt, int maxLength) {
        while (true) {
            String value = DBConnection.readLine(prompt).trim();
            if (!value.isEmpty() && value.length() <= maxLength) return value;
            System.out.println("Enter a non-empty value (maximum " + maxLength + " characters).");
        }
    }

    private static String readEmail() {
        while (true) {
            String email = readText("Enter email: ", 100);
            if (email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) return email;
            System.out.println("Invalid email. Example: student@gmail.com");
        }
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(DBConnection.readLine(prompt).trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Print validation message and ask again.
            }
            System.out.println("Enter a whole number between " + min + " and " + max + ".");
        }
    }

    private static double readMarks() {
        while (true) {
            try {
                double value = Double.parseDouble(DBConnection.readLine("Enter marks (0-100): ").trim());
                if (Double.isFinite(value) && value >= 0 && value <= 100) return value;
            } catch (NumberFormatException ignored) {
                // Print validation message and ask again.
            }
            System.out.println("Marks must be a number between 0 and 100.");
        }
    }
}
