package librarydesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LibraryTest {
    private static Clock on(String day) {
        return Clock.fixed(Instant.parse(day + "T10:00:00Z"), ZoneOffset.UTC);
    }

    private static Library sample() {
        Library library = new Library(on("2026-01-01"));
        library.addBook(new Book("1", "Clean Code", "Martin", 1));
        for (String isbn : new String[] {"2", "3", "4"}) {
            library.addBook(new Book(isbn, "Book " + isbn, "Someone", 2));
        }
        return library;
    }

    @Test
    void issuingReducesAvailabilityAndStopsAtZero() {
        Library library = sample();
        library.issue("1", "Asha");
        assertEquals(0, library.available("1"));
        assertThrows(IllegalStateException.class, () -> library.issue("1", "Ravi"));
    }

    @Test
    void memberLimits() {
        Library library = sample();
        library.issue("2", "Asha");
        assertThrows(IllegalStateException.class, () -> library.issue("2", "Asha"));
        library.issue("3", "Asha");
        library.issue("4", "Asha");
        assertThrows(IllegalStateException.class, () -> library.issue("1", "Asha"));
    }

    @Test
    void finesStartAfterTheDueDateAndSurviveReload(@TempDir Path dir) throws IOException {
        Library library = sample();
        library.issue("1", "Asha, \"A\"");
        Path file = dir.resolve("library.db");
        Storage.save(library, file);
        Storage.save(library, file);
        assertEquals(0, Storage.load(file, on("2026-01-15")).giveBack("1", "Asha, \"A\""));
        assertEquals(15, Storage.load(file, on("2026-01-18")).giveBack("1", "Asha, \"A\""));
    }

    @Test
    void searchAndValidation() {
        Library library = sample();
        assertEquals(1, library.search("martin").size());
        assertThrows(IllegalArgumentException.class, () -> library.available("99"));
        assertThrows(IllegalArgumentException.class, () -> library.addBook(new Book("1", "x", "y", 1)));
        assertThrows(IllegalArgumentException.class, () -> new Book("5", "x", "y", 0));
    }
}
