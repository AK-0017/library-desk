package librarydesk;

public record Book(String isbn, String title, String author, int copies) {
    public Book {
        if (isbn.isBlank() || title.isBlank() || author.isBlank()) {
            throw new IllegalArgumentException("ISBN, title and author are required");
        }
        if (copies < 1) {
            throw new IllegalArgumentException("A book needs at least one copy");
        }
    }
}
