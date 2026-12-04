import java.sql.*;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in);
             Connection conn = DBConnection.getConnection(sc)) {
            StudentDAO dao = new StudentDAO(conn);
            System.out.println("Database Connected!");

            while (true) {
                System.out.println("\n===== STUDENT DAO SYSTEM =====");
                System.out.println("1. Add Student");
                System.out.println("2. View All Students");
                System.out.println("3. Search by ID");
                System.out.println("4. Update Student");
                System.out.println("5. Delete Student");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");
                if (!sc.hasNextLine()) break;
                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1": {
                            Student s = readStudent(sc);
                            System.out.println(dao.addStudent(s)
                                ? "Student added!" : "Insert unsuccessful.");
                            break;
                        }
                        case "2": {
                            List<Student> students = dao.getAllStudents();
                            if (students.isEmpty()) {
                                System.out.println("No students found.");
                            }
                            for (Student s : students) printStudent(s);
                            break;
                        }
                        case "3": {
                            Student s = dao.findById(readId(sc));
                            if (s == null) System.out.println("Student not found.");
                            else printStudent(s);
                            break;
                        }
                        case "4": {
                            int id = readId(sc);
                            if (dao.findById(id) == null) {
                                System.out.println("Student not found.");
                                break;
                            }
                            Student s = readStudent(sc);
                            s.setId(id);
                            System.out.println(dao.updateStudent(s)
                                ? "Student updated!" : "No row updated.");
                            break;
                        }
                        case "5": {
                            int id = readId(sc);
                            System.out.print("Confirm deletion (yes/no): ");
                            if (!sc.nextLine().trim().equalsIgnoreCase("yes")) {
                                System.out.println("Deletion cancelled.");
                                break;
                            }
                            System.out.println(dao.deleteStudent(id)
                                ? "Student deleted!" : "Student not found.");
                            break;
                        }
                        case "6":
                            System.out.println("Thank you!");
                            return;
                        default:
                            System.out.println("Invalid choice.");
                    }
                } catch (SQLException e) {
                    printError(e);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            printError(e);
        }
    }

    private static int readId(Scanner sc) {
        System.out.print("Enter student ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
        return id;
    }

    private static Student readStudent(Scanner sc) {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Age: ");
        int age = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Course: ");
        String course = sc.nextLine().trim();
        System.out.print("Marks: ");
        double marks = Double.parseDouble(sc.nextLine().trim());
        if (name.isEmpty() || name.length() > 100 ||
            course.isEmpty() || course.length() > 50 || age <= 0 ||
            email.length() > 100 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") ||
            !Double.isFinite(marks) || marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Check name, email, age, course and marks (0-100).");
        }
        return new Student(name, email, age, course, marks);
    }

    private static void printStudent(Student s) {
        System.out.printf("%d | %s | %s | %d | %s | %.2f%n",
            s.getId(), s.getName(), s.getEmail(), s.getAge(),
            s.getCourse(), s.getMarks());
    }

    private static void printError(SQLException e) {
        while (e != null) {
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
            e = e.getNextException();
        }
    }
}
