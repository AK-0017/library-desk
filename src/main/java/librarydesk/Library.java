package librarydesk;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Library rules. It knows nothing about the console or files. */
public class Library {
    static final int LOAN_DAYS = 14;
    static final int MAX_LOANS = 3;
    static final int FINE_PER_DAY = 5;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private final Clock clock;

    public Library(Clock clock) {
        this.clock = clock;
    }

    public void addBook(Book book) {
        if (books.putIfAbsent(book.isbn(), book) != null) {
            throw new IllegalArgumentException("ISBN already exists");
        }
    }

    public int available(String isbn) {
        Book book = find(isbn);
        return book.copies() - (int) loans.stream().filter(l -> l.isbn().equals(isbn)).count();
    }

    public Loan issue(String isbn, String member) {
        if (member.isBlank()) {
            throw new IllegalArgumentException("Member name is required");
        }
        if (available(isbn) == 0) {
            throw new IllegalStateException("No copies available");
        }
        List<Loan> mine = loans.stream().filter(l -> l.member().equals(member)).toList();
        if (mine.size() >= MAX_LOANS) {
            throw new IllegalStateException("Member already has " + MAX_LOANS + " books");
        }
        if (mine.stream().anyMatch(l -> l.isbn().equals(isbn))) {
            throw new IllegalStateException("Member already has this book");
        }
        Loan loan = new Loan(isbn, member, LocalDate.now(clock).plusDays(LOAN_DAYS));
        loans.add(loan);
        return loan;
    }

    /** Returns the fine in rupees. */
    public long giveBack(String isbn, String member) {
        Loan loan = loans.stream()
                .filter(l -> l.isbn().equals(isbn) && l.member().equals(member))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No such loan"));
        loans.remove(loan);
        return Math.max(0, ChronoUnit.DAYS.between(loan.due(), LocalDate.now(clock))) * FINE_PER_DAY;
    }

    public List<Book> search(String text) {
        String query = text.toLowerCase();
        return books.values().stream()
                .filter(b -> b.title().toLowerCase().contains(query) || b.author().toLowerCase().contains(query))
                .toList();
    }

    public List<Book> books() {
        return List.copyOf(books.values());
    }

    public List<Loan> loans() {
        return List.copyOf(loans);
    }

    void restore(Loan loan) {
        find(loan.isbn());
        loans.add(loan);
    }

    private Book find(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Unknown ISBN");
        }
        return book;
    }
}
