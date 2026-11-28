package librarydesk;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Path file = Path.of("library.db");
        Library library = Storage.load(file, Clock.systemDefaultZone());
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("\n1 Add  2 Search  3 Issue  4 Return  5 Loans  0 Exit\n> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "0" -> {
                        return;
                    }
                    case "1" -> {
                        library.addBook(new Book(ask(in, "ISBN"), ask(in, "Title"), ask(in, "Author"),
                                Integer.parseInt(ask(in, "Copies"))));
                        System.out.println("Added.");
                    }
                    case "2" -> {
                        for (Book b : library.search(ask(in, "Title or author"))) {
                            System.out.printf("%s | %s by %s | %d of %d free%n",
                                    b.isbn(), b.title(), b.author(), library.available(b.isbn()), b.copies());
                        }
                    }
                    case "3" -> System.out.println("Due " + library.issue(ask(in, "ISBN"), ask(in, "Member")).due());
                    case "4" -> System.out.println("Fine: Rs " + library.giveBack(ask(in, "ISBN"), ask(in, "Member")));
                    case "5" -> library.loans().forEach(l ->
                            System.out.println(l.isbn() + " | " + l.member() + " | due " + l.due()));
                    default -> System.out.println("Choose 0 to 5.");
                }
                Storage.save(library, file);
            } catch (NumberFormatException e) {
                System.out.println("Copies must be a whole number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static String ask(Scanner in, String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }
}
