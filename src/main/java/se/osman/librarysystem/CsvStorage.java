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

    /** Quotes a field if it contains a comma, quote or line break. */
    static String escape(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Splits one CSV line into fields, honouring quoted fields. */
    static List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (c == '"') {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private List<List<String>> readRows(String fileName) throws IOException {
        Path file = directory.resolve(fileName);
        if (!Files.exists(file)) {
            return List.of();
        }
        return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(CsvStorage::parseLine)
                .toList();
    }

    public void saveBooks(List<Book> books) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(BOOKS_HEADER);
        for (Book b : books) {
            lines.add(String.join(",", escape(b.getIsbn()), escape(b.getTitle()), escape(b.getAuthor()),
                    String.valueOf(b.getYear()), String.valueOf(b.getTotalCopies())));
        }
        Files.createDirectories(directory);
        Files.write(directory.resolve(BOOKS_FILE), lines, StandardCharsets.UTF_8);
    }

    public List<Book> loadBooks() throws IOException {
        List<Book> books = new ArrayList<>();
        for (List<String> row : readRows(BOOKS_FILE)) {
            books.add(new Book(row.get(0), row.get(1), row.get(2),
                    Integer.parseInt(row.get(3)), Integer.parseInt(row.get(4))));
        }
        return books;
    }

    public void saveMembers(List<Member> members) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(MEMBERS_HEADER);
        for (Member m : members) {
            lines.add(String.join(",", escape(m.getId()), escape(m.getName()), escape(m.getEmail()),
                    String.valueOf(m.getMaxLoans())));
        }
        Files.createDirectories(directory);
        Files.write(directory.resolve(MEMBERS_FILE), lines, StandardCharsets.UTF_8);
    }

    public List<Member> loadMembers() throws IOException {
        List<Member> members = new ArrayList<>();
        for (List<String> row : readRows(MEMBERS_FILE)) {
            members.add(new Member(row.get(0), row.get(1), row.get(2), Integer.parseInt(row.get(3))));
        }
        return members;
    }

    /** Writes all books and members of the library. */
    public void save(Library library) throws IOException {
        saveBooks(library.getBooks());
        saveMembers(library.getMembers());
    }

    /** Reads books and members from disk into the given library. */
    public void loadInto(Library library) throws IOException {
        loadBooks().forEach(library::addBook);
        loadMembers().forEach(library::registerMember);
    }
}
