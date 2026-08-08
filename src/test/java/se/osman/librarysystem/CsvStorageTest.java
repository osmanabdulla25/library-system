package se.osman.librarysystem;

import static se.osman.librarysystem.Assert.assertEquals;
import static se.osman.librarysystem.Assert.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class CsvStorageTest {

    private static void escapesAndParsesQuotedFields() {
        String line = String.join(",", CsvStorage.escape("Hunt, Andrew"), CsvStorage.escape("The \"Pragmatic\" one"), "1999");
        assertEquals("\"Hunt, Andrew\",\"The \"\"Pragmatic\"\" one\",1999", line);
        assertEquals(List.of("Hunt, Andrew", "The \"Pragmatic\" one", "1999"), CsvStorage.parseLine(line));
    }

    private static void roundTripsLibrary() throws IOException {
        Path dir = Files.createTempDirectory("library-test");
        try {
            CsvStorage storage = new CsvStorage(dir);
            storage.save(LibraryTest.sampleLibrary());

            Library loaded = new Library();
            storage.loadInto(loaded);
            assertEquals(2, loaded.getBooks().size());
            assertEquals("Robert C. Martin", loaded.findBook(LibraryTest.CLEAN_CODE).orElseThrow().getAuthor());
            assertEquals(2, loaded.findBook(LibraryTest.CLEAN_CODE).orElseThrow().getTotalCopies());
            assertEquals(1, loaded.findMember("M2").orElseThrow().getMaxLoans());
        } finally {
            try (Stream<Path> files = Files.walk(dir)) {
                files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    public static void run() {
        System.out.println("CsvStorageTest");
        test("escapes and parses quoted fields", CsvStorageTest::escapesAndParsesQuotedFields);
        test("round-trips library", CsvStorageTest::roundTripsLibrary);
    }
}
