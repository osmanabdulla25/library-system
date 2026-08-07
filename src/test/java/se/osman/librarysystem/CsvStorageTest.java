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
}
