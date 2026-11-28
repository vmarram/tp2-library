package library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LibraryTest {
    private static final String ISBN = "978-0-00-000001-1";
    private static final LocalDate DAY = LocalDate.of(2026, 10, 1);
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
        library.addBook(new Book(ISBN, "Software Engineering", 2016));
        library.addCopy(ISBN, "C-001");
        library.registerMember(new Member("M-01", "First member"));
    }

    @Test
    void lendingMakesTheCopyUnavailable() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(library.findCopy("C-001").isAvailable());
        assertEquals(DAY.plusDays(14), loan.getDueDate());
    }

    @Test
    void unavailableCopyCannotBeLent() {
        library.lend("M-01", "C-001", DAY);
        library.registerMember(new Member("M-02", "Second member"));
        assertThrows(IllegalStateException.class,
                () -> library.lend("M-02", "C-001", DAY));
    }

    @Test
    void memberCannotHaveMoreThanFiveLoans() {
        for (int i = 2; i <= 6; i++) {
            library.addCopy(ISBN, "C-00" + i);
        }
        for (int i = 1; i <= 5; i++) {
            library.lend("M-01", "C-00" + i, DAY);
        }
        assertThrows(IllegalStateException.class,
                () -> library.lend("M-01", "C-006", DAY));
    }

    @Test
    void unknownMemberCausesIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-99", "C-001", DAY));
    }

    @Test
    void unknownCopyCausesIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> library.lend("M-01", "C-999", DAY));
    }

    @Test
    void returningMakesTheCopyAvailableAgain() {
        library.lend("M-01", "C-001", DAY);
        library.returnCopy("C-001", DAY.plusDays(3));
        assertTrue(library.findCopy("C-001").isAvailable());
    }

    @Test
    void returningACopyNotOnLoanIsRefused() {
        assertThrows(IllegalStateException.class,
                () -> library.returnCopy("C-001", DAY));
    }

    @Test
    void loanIsLateOnlyAfterTheDueDate() {
        Loan loan = library.lend("M-01", "C-001", DAY);
        assertFalse(loan.isLate(DAY.plusDays(14)));
        assertTrue(loan.isLate(DAY.plusDays(15)));
    }
    @Test
    void searchIgnoresCase() {
        List<Book> found = library.searchByTitle("software");
        assertEquals(1, found.size());
        assertEquals(ISBN, found.get(0).getIsbn());
    }

    @Test
    void searchWithNoMatchReturnsEmptyList() {
        assertTrue(library.searchByTitle("cooking").isEmpty());
    }
}
