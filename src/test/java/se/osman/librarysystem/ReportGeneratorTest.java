package se.osman.librarysystem;

import static se.osman.librarysystem.Assert.assertEquals;
import static se.osman.librarysystem.Assert.assertTrue;
import static se.osman.librarysystem.Assert.test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportGeneratorTest {

    private static void ranksMostBorrowedBooks() throws Exception {
        Library library = LibraryTest.sampleLibrary();
        library.borrow("M1", LibraryTest.CLEAN_CODE);
        library.returnBook("M1", LibraryTest.CLEAN_CODE);
        library.borrow("M2", LibraryTest.CLEAN_CODE);
        library.borrow("M1", LibraryTest.EFFECTIVE_JAVA);

        Map<Book, Long> top = new ReportGenerator(library, new FineCalculator()).mostBorrowedBooks(5);
        List<String> titles = top.keySet().stream().map(Book::getTitle).toList();
        assertEquals(List.of("Clean Code", "Effective Java"), titles);
        assertEquals(2L, top.values().iterator().next());
    }

    private static void listsOverdueLoansWithFines() throws Exception {
        Library library = LibraryTest.sampleLibrary();
        ReportGenerator reports = new ReportGenerator(library, new FineCalculator());
        assertEquals("No overdue loans.", reports.overdueReport(LibraryTest.TODAY));

        library.borrow("M2", LibraryTest.EFFECTIVE_JAVA);
        LocalDate later = LibraryTest.TODAY.plusDays(Library.LOAN_PERIOD_DAYS + 2);
        String report = reports.overdueReport(later);
        assertTrue(report.contains("Erik"), "report names the member");
        assertTrue(report.contains("2 day(s) late"), "report shows days late");
        assertTrue(report.contains("10.00 kr"), "report shows the fine");
    }

    public static void run() {
        System.out.println("ReportGeneratorTest");
        test("ranks most borrowed books", ReportGeneratorTest::ranksMostBorrowedBooks);
        test("lists overdue loans with fines", ReportGeneratorTest::listsOverdueLoansWithFines);
    }
}
