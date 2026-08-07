package se.osman.librarysystem;

import static se.osman.librarysystem.Assert.assertEquals;
import static se.osman.librarysystem.Assert.assertFalse;
import static se.osman.librarysystem.Assert.assertThrows;
import static se.osman.librarysystem.Assert.assertTrue;
import static se.osman.librarysystem.Assert.test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

public class LibraryTest {
    static final LocalDate TODAY = LocalDate.of(2026, 3, 1);
    static final String EFFECTIVE_JAVA = "978-0-13-468599-1";
    static final String CLEAN_CODE = "9780132350884";

    /** A library with two books and two members, frozen at {@link #TODAY}. */
    static Library sampleLibrary() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        Library library = new Library(clock);
        library.addBook(new Book(EFFECTIVE_JAVA, "Effective Java", "Joshua Bloch", 2018, 1));
        library.addBook(new Book(CLEAN_CODE, "Clean Code", "Robert C. Martin", 2008, 2));
        library.registerMember(new Member("M1", "Anna", "anna@example.com"));
        library.registerMember(new Member("M2", "Erik", "erik@example.com", 1));
        return library;
    }

    private static void addsBooksAndMergesCopies() {
        Library library = sampleLibrary();
        library.addBook(new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018, 2));
        assertEquals(2, library.getBooks().size());
        assertEquals(3, library.findBook(EFFECTIVE_JAVA).orElseThrow().getTotalCopies());
        assertThrows(IllegalArgumentException.class,
                () -> library.addBook(new Book("1234567890", "Bad", "Nobody", 2000, 1)));
    }

    private static void borrowCreatesLoanWithDueDate() throws Exception {
        Library library = sampleLibrary();
        Loan loan = library.borrow("M1", EFFECTIVE_JAVA);
        assertEquals(TODAY.plusDays(Library.LOAN_PERIOD_DAYS), loan.getDueDate());
        assertFalse(library.findBook(EFFECTIVE_JAVA).orElseThrow().isAvailable(), "last copy is lent out");
        assertThrows(BookNotAvailableException.class, () -> library.borrow("M2", EFFECTIVE_JAVA));
    }

    private static void enforcesLoanLimit() throws Exception {
        Library library = sampleLibrary();
        library.borrow("M2", CLEAN_CODE);
        assertThrows(LoanLimitExceededException.class, () -> library.borrow("M2", EFFECTIVE_JAVA));
    }

    private static void returnFreesCopy() throws Exception {
        Library library = sampleLibrary();
        library.borrow("M1", EFFECTIVE_JAVA);
        Loan loan = library.returnBook("M1", EFFECTIVE_JAVA);
        assertTrue(loan.isReturned(), "loan should be closed");
        assertTrue(library.findBook(EFFECTIVE_JAVA).orElseThrow().isAvailable(), "copy is back");
        assertThrows(IllegalStateException.class, () -> library.returnBook("M1", EFFECTIVE_JAVA));
        library.borrow("M1", CLEAN_CODE);
        assertThrows(IllegalStateException.class, () -> library.removeBook(CLEAN_CODE));
    }

    private static void reservationQueueHoldsReturnedCopy() throws Exception {
        Library library = sampleLibrary();
        library.registerMember(new Member("M3", "Sara", "sara@example.com"));
        library.borrow("M1", EFFECTIVE_JAVA);
        assertEquals(1, library.reserve("M2", EFFECTIVE_JAVA));
        assertEquals(2, library.reserve("M3", EFFECTIVE_JAVA));
        library.returnBook("M1", EFFECTIVE_JAVA);
        assertEquals("M2", library.nextInQueue(EFFECTIVE_JAVA).orElseThrow().getId());
        assertThrows(BookNotAvailableException.class, () -> library.borrow("M3", EFFECTIVE_JAVA));
        library.borrow("M2", EFFECTIVE_JAVA);
        assertEquals(List.of("Sara"), library.getReservationQueue(EFFECTIVE_JAVA).stream().map(Member::getName).toList());
    }

    private static void searchesByTitleAuthorAndIsbn() {
        Library library = sampleLibrary();
        assertEquals(1, library.searchByTitle("clean").size());
        assertEquals("Effective Java", library.searchByAuthor("BLOCH").get(0).getTitle());
        assertTrue(library.searchByIsbn("978 0 13 235088 4").isPresent(), "ISBN search ignores spaces");
        assertTrue(library.searchByTitle("cobol").isEmpty(), "no match expected");
    }

    private static void findsOverdueLoansAndFines() throws Exception {
        Library library = sampleLibrary();
        library.borrow("M1", EFFECTIVE_JAVA);
        library.borrow("M1", CLEAN_CODE);
        LocalDate later = TODAY.plusDays(Library.LOAN_PERIOD_DAYS + 3);
        assertTrue(library.overdueLoans(TODAY).isEmpty(), "nothing overdue on loan day");
        assertEquals(2, library.overdueLoans(later).size());
        assertEquals(new BigDecimal("30.00"), library.totalFineFor("M1", new FineCalculator(), later));
    }

    public static void run() {
        System.out.println("LibraryTest");
        test("adds books and merges copies", LibraryTest::addsBooksAndMergesCopies);
        test("borrow creates loan with due date", LibraryTest::borrowCreatesLoanWithDueDate);
        test("enforces loan limit", LibraryTest::enforcesLoanLimit);
        test("return frees copy", LibraryTest::returnFreesCopy);
        test("reservation queue holds returned copy", LibraryTest::reservationQueueHoldsReturnedCopy);
        test("searches by title, author and ISBN", LibraryTest::searchesByTitleAuthorAndIsbn);
        test("finds overdue loans and fines", LibraryTest::findsOverdueLoansAndFines);
    }
}
