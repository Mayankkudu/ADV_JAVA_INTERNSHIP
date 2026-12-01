import java.io.Serializable;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Library implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Book> books = new ArrayList<>();
    private final Repository<Book> bookRepo = new Repository<>(new HashMap<>());
    private final Repository<Member> memberRepo = new Repository<>(new LinkedHashMap<>());
    private final Set<Integer> bookIds = new HashSet<>();
    private final Set<String> categories = new TreeSet<>();
    private final Map<Integer, Queue<Integer>> waitingLists = new HashMap<>();
    private final LinkedList<String> activityLog = new LinkedList<>();

    public void addBook(Book book) {
        if (!bookIds.add(book.id)) {
            System.out.println("Book ID already exists!");
            return;
        }
        books.add(book);
        bookRepo.add(book.id, book);
        categories.add(book.category);
        log("Book added: " + book.title);
        System.out.println("Book added successfully!");
    }

    public void removeBook(int id) {
        Iterator<Book> it = books.iterator();
        while (it.hasNext()) {
            Book b = it.next();
            if (b.id == id) {
                if (!b.available) {
                    System.out.println("Cannot remove an issued book!");
                    return;
                }
                it.remove();
                bookRepo.remove(id);
                bookIds.remove(id);
                waitingLists.remove(id);
                if (books.stream().noneMatch(x -> x.category.equals(b.category))) {
                    categories.remove(b.category);
                }
                log("Book removed: " + b.title);
                System.out.println("Book removed successfully!");
                return;
            }
        }
        System.out.println("Book not found!");
    }

    public void viewBooks() {
        if (books.isEmpty()) System.out.println("No books available.");
        else books.forEach(System.out::println);
    }

    public void addMember(Member member) {
        if (!memberRepo.add(member.id, member)) {
            System.out.println("Member ID already exists!");
            return;
        }
        log("Member registered: " + member.name);
        System.out.println("Member registered successfully!");
    }

    public void viewMembers() {
        if (memberRepo.getAll().isEmpty()) System.out.println("No members registered.");
        else memberRepo.getAll().forEach(System.out::println);
    }

    public void findBook(int id) {
        Book b = bookRepo.findById(id);
        System.out.println(b == null ? "Book not found!" : b.toString());
    }

    public void issueBook(int bookId, int memberId) {
        Book b = bookRepo.findById(bookId);
        Member m = memberRepo.findById(memberId);
        if (b == null || m == null) {
            System.out.println("Invalid book or member ID!");
            return;
        }
        if (m.issuedBooks.contains(b)) {
            System.out.println("Member already has this book!");
            return;
        }
        if (b.available) {
            assignBook(b, m);
        } else {
            Queue<Integer> q = waitingLists.computeIfAbsent(bookId, k -> new LinkedList<>());
            if (q.contains(memberId)) {
                System.out.println("Member already in waiting list!");
                return;
            }
            q.offer(memberId);
            log(m.name + " joined waiting list for " + b.title);
            System.out.println("Book already issued. Added to waiting list.");
        }
    }

    private void assignBook(Book b, Member m) {
        b.available = false;
        m.issuedBooks.add(b);
        log(b.title + " issued to " + m.name);
        System.out.println("Book issued to " + m.name);
    }

    public void returnBook(int bookId, int memberId) {
        Book b = bookRepo.findById(bookId);
        Member m = memberRepo.findById(memberId);
        if (b == null || m == null || !m.issuedBooks.remove(b)) {
            System.out.println("Invalid return: member does not hold this book!");
            return;
        }
        b.available = true;
        log(b.title + " returned by " + m.name);
        System.out.println("Book returned successfully!");
        Queue<Integer> q = waitingLists.get(bookId);
        if (q != null && !q.isEmpty()) {
            Member next = memberRepo.findById(q.poll());
            assignBook(b, next);
            if (q.isEmpty()) waitingLists.remove(bookId);
        }
    }

    public void viewWaitingList(int bookId) {
        if (bookRepo.findById(bookId) == null) {
            System.out.println("Book not found!");
            return;
        }
        Queue<Integer> q = waitingLists.get(bookId);
        if (q == null || q.isEmpty()) {
            System.out.println("Waiting list is empty.");
            return;
        }
        int pos = 1;
        for (int id : q) {
            System.out.println(pos++ + ". " + memberRepo.findById(id));
        }
    }

    public void searchBooks(int field, String keyword) {
        String key = keyword.toLowerCase(Locale.ROOT);
        Predicate<Book> condition;
        switch (field) {
            case 1: condition = b -> b.title.toLowerCase(Locale.ROOT).contains(key); break;
            case 2: condition = b -> b.author.toLowerCase(Locale.ROOT).contains(key); break;
            case 3: condition = b -> b.category.toLowerCase(Locale.ROOT).contains(key); break;
            default: System.out.println("Invalid search option!"); return;
        }
        List<Book> result = books.stream().filter(condition).collect(Collectors.toList());
        if (result.isEmpty()) System.out.println("No matching books.");
        else result.forEach(System.out::println);
    }

    public void sortBooks(int field) {
        switch (field) {
            case 1: Collections.sort(books); break;
            case 2: books.sort(Comparator.comparing(b -> b.title, String.CASE_INSENSITIVE_ORDER)); break;
            case 3: books.sort(Comparator.comparing(b -> b.author, String.CASE_INSENSITIVE_ORDER)); break;
            case 4: books.sort(Comparator.comparingDouble((Book b) -> b.price).reversed()); break;
            default: System.out.println("Invalid sorting option!"); return;
        }
        viewBooks();
    }

    public void traverseBooks() {
        ListIterator<Book> it = books.listIterator();
        System.out.println("Forward:");
        while (it.hasNext()) System.out.println(it.next());
        System.out.println("Backward:");
        while (it.hasPrevious()) System.out.println(it.previous());
    }

    public void reports() {
        Map<String, Long> counts = books.stream().collect(
                Collectors.groupingBy(b -> b.category, HashMap::new, Collectors.counting()));
        System.out.println("Books per category:");
        categories.forEach(c -> System.out.println(c + ": " + counts.get(c)));
        double total = books.stream().mapToDouble(b -> b.price).sum();
        System.out.printf("Total library value: Rs.%.2f%n", total);
        System.out.println("Most expensive book:");
        books.stream().max(Comparator.comparingDouble(b -> b.price))
                .ifPresentOrElse(System.out::println, () -> System.out.println("No books."));
        System.out.println("Members with issued books:");
        List<String> lines = issuedReportLines();
        if (lines.isEmpty()) System.out.println("None.");
        else lines.forEach(System.out::println);
    }

    public List<String> issuedReportLines() {
        return memberRepo.getAll().stream()
                .filter(m -> !m.issuedBooks.isEmpty())
                .flatMap(m -> m.issuedBooks.stream().map(b ->
                        m.id + " | " + m.name + " | " + b.id + " | " + b.title))
                .collect(Collectors.toList());
    }

    private void log(String activity) {
        activityLog.addFirst(activity);
        if (activityLog.size() > 10) activityLog.removeLast();
    }

    public void viewActivities() {
        if (activityLog.isEmpty()) System.out.println("No recent activities.");
        else activityLog.forEach(System.out::println);
    }

    public void viewCategories() {
        if (categories.isEmpty()) System.out.println("No categories available.");
        else categories.forEach(System.out::println);
    }
}
