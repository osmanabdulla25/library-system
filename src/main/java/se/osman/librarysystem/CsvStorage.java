package se.osman.librarysystem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads books and members as CSV files in a directory.
 * Loans are kept in memory only.
 */
public class CsvStorage {
    static final String BOOKS_FILE = "books.csv";
    static final String MEMBERS_FILE = "members.csv";
    private static final String BOOKS_HEADER = "isbn,title,author,year,copies";
    private static final String MEMBERS_HEADER = "id,name,email,maxLoans";

    private final Path directory;

    public CsvStorage(Path directory) {
        this.directory = directory;
    }

    public Path getDirectory() {
        return directory;
    }
}
