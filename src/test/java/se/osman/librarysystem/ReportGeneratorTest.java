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
}
