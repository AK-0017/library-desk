package librarydesk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/** Saves one record per line. Fields are Base64 encoded, so any character is safe. */
public final class Storage {
    private Storage() {
    }

    public static void save(Library library, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Book b : library.books()) {
            lines.add(line("B", b.isbn(), b.title(), b.author(), String.valueOf(b.copies())));
        }
        for (Loan l : library.loans()) {
            lines.add(line("L", l.isbn(), l.member(), l.due().toString()));
        }
        // Write a temporary file first so a crash cannot leave a half-written one.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, lines);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public static Library load(Path file, Clock clock) throws IOException {
        Library library = new Library(clock);
        if (!Files.exists(file)) {
            return library;
        }
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split(",");
            String[] f = Arrays.stream(parts).skip(1)
                    .map(p -> new String(Base64.getDecoder().decode(p), StandardCharsets.UTF_8))
                    .toArray(String[]::new);
            if (parts[0].equals("B")) {
                library.addBook(new Book(f[0], f[1], f[2], Integer.parseInt(f[3])));
            } else {
                library.restore(new Loan(f[0], f[1], LocalDate.parse(f[2])));
            }
        }
        return library;
    }

    private static String line(String type, String... fields) {
        return type + "," + Arrays.stream(fields)
                .map(s -> Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)))
                .collect(Collectors.joining(","));
    }
}
