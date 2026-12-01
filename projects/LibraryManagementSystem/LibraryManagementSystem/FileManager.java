import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class FileManager {
    private static final Path DATA = Paths.get("library.ser");

    public static void saveLibrary(Library library) throws IOException {
        Path temp = Paths.get("library.ser.tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
            out.writeObject(library);
        }
        try {
            Files.move(temp, DATA, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, DATA, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static Library loadLibrary() throws IOException, ClassNotFoundException {
        if (Files.notExists(DATA)) return new Library();
        // Only load the local file created by this application.
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA))) {
            Object data = in.readObject();
            if (!(data instanceof Library)) throw new IOException("Invalid library file.");
            return (Library) data;
        }
    }

    public static void exportReport(Library library) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get("report.txt"), StandardCharsets.UTF_8)) {
            writer.write("ISSUED BOOKS REPORT");
            writer.newLine();
            writer.write("Member ID | Member Name | Book ID | Title");
            writer.newLine();
            java.util.List<String> lines = library.issuedReportLines();
            if (lines.isEmpty()) {
                writer.write("No issued books.");
                writer.newLine();
            }
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}
