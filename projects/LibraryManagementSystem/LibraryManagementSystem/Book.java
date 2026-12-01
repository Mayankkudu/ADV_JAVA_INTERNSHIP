import java.io.Serializable;

public class Book implements Comparable<Book>, Serializable {
    private static final long serialVersionUID = 1L;
    final int id;
    final String title, author, category;
    final double price;
    boolean available = true;

    public Book(int id, String title, String author, String category, double price) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
    }

    @Override
    public int compareTo(Book other) {
        return Integer.compare(id, other.id);
    }

    @Override
    public String toString() {
        return String.format("%d | %s | %s | %s | Rs.%.2f | %s",
                id, title, author, category, price, available ? "Available" : "Issued");
    }
}
