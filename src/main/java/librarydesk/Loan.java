package librarydesk;

import java.time.LocalDate;

public record Loan(String isbn, String member, LocalDate due) {
}
