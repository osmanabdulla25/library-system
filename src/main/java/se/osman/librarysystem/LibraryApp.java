package se.osman.librarysystem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu-based console front end for the library system.
 */
public class LibraryApp {
    private static final Path DATA_DIR = Path.of("data");

    private final Library library;
    private final CsvStorage storage;
    private final FineCalculator fineCalculator = new FineCalculator();
    private final ReportGenerator reports;
    private final Scanner in;

    public LibraryApp(Library library, CsvStorage storage, Scanner in) {
        this.library = library;
        this.storage = storage;
        this.in = in;
        this.reports = new ReportGenerator(library, fineCalculator);
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private int promptInt(String label) {
        while (true) {
            String value = prompt(label);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static void printList(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            System.out.println(emptyMessage);
        }
        items.forEach(item -> System.out.println("  " + item));
    }

    private void addBook() {
        String isbn = prompt("ISBN");
        if (!IsbnValidator.isValid(isbn)) {
            System.out.println("That is not a valid ISBN-10 or ISBN-13.");
            return;
        }
        Book book = new Book(isbn, prompt("Title"), prompt("Author"), promptInt("Year"), promptInt("Copies"));
        System.out.println("Saved: " + library.addBook(book));
    }

    private void searchBooks() {
        String query = prompt("Search (title, author or ISBN)");
        List<Book> hits = library.searchByIsbn(query).map(List::of)
                .orElseGet(() -> {
                    List<Book> byTitle = library.searchByTitle(query);
                    return byTitle.isEmpty() ? library.searchByAuthor(query) : byTitle;
                });
        printList(hits, "No books matched \"" + query + "\".");
    }

    private void removeBook() {
        library.removeBook(prompt("ISBN"));
        System.out.println("Book removed.");
    }

    private void registerMember() {
        String id = prompt("Member id");
        String name = prompt("Name");
        String email = prompt("Email");
        library.registerMember(new Member(id, name, email));
        System.out.println("Welcome, " + name + "!");
    }

    private void showMember() {
        String id = prompt("Member id");
        System.out.println(library.findMember(id).orElseThrow(() -> new NoSuchElementException("No member " + id)));
        printList(library.loansFor(id), "No active loans.");
        System.out.println("Outstanding fines: " + library.totalFineFor(id, fineCalculator, library.today()) + " kr");
    }

    private void borrowBook() {
        try {
            Loan loan = library.borrow(prompt("Member id"), prompt("ISBN"));
            System.out.println("Borrowed! Please return by " + loan.getDueDate() + ".");
        } catch (BookNotAvailableException | LoanLimitExceededException e) {
            System.out.println(e.getMessage());
        }
    }

    private void returnBook() {
        Loan loan = library.returnBook(prompt("Member id"), prompt("ISBN"));
        System.out.println("Returned \"" + loan.getBook().getTitle() + "\".");
        if (loan.daysOverdue(library.today()) > 0) {
            System.out.println("Late fee: " + fineCalculator.calculate(loan, library.today()) + " kr");
        }
        library.nextInQueue(loan.getBook().getIsbn())
                .ifPresent(m -> System.out.println("Notify " + m.getName() + " <" + m.getEmail() + ">: book is ready."));
    }

    private void reserveBook() {
        int position = library.reserve(prompt("Member id"), prompt("ISBN"));
        System.out.println("Reserved. Position in queue: " + position);
    }

    private void showReports() {
        System.out.println(reports.mostBorrowedReport(5));
        System.out.println(reports.overdueReport(library.today()));
    }

    private void save() throws IOException {
        storage.save(library);
        System.out.println("Saved to " + storage.getDirectory().toAbsolutePath());
    }

    private static void addSampleData(Library library) {
        library.addBook(new Book("978-0-13-468599-1", "Effective Java", "Joshua Bloch", 2018, 2));
        library.addBook(new Book("978-0-13-235088-4", "Clean Code", "Robert C. Martin", 2008, 3));
        library.addBook(new Book("0-201-61622-X", "The Pragmatic Programmer", "Andrew Hunt", 1999, 1));
        library.registerMember(new Member("M1", "Anna Svensson", "anna@example.com"));
        library.registerMember(new Member("M2", "Erik Lind", "erik@example.com", 2));
    }

    private static void printMenu() {
        System.out.println("""

                === Library ===
                 1. List books        2. Search books     3. Add book
                 4. Remove book       5. Register member  6. Show member
                 7. Borrow            8. Return           9. Reserve
                10. Reports          11. Save             0. Exit""");
    }

    public void run() {
        while (true) {
            printMenu();
            System.out.print("Choice: ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printList(library.getBooks(), "The catalogue is empty.");
                    case "2" -> searchBooks();
                    case "3" -> addBook();
                    case "4" -> removeBook();
                    case "5" -> registerMember();
                    case "6" -> showMember();
                    case "7" -> borrowBook();
                    case "8" -> returnBook();
                    case "9" -> reserveBook();
                    case "10" -> showReports();
                    case "11" -> save();
                    case "0" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Unknown choice: " + choice);
                }
            } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Could not save: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Library library = new Library();
        CsvStorage storage = new CsvStorage(DATA_DIR);
        if (Files.exists(DATA_DIR.resolve(CsvStorage.BOOKS_FILE))) {
            storage.loadInto(library);
        } else {
            addSampleData(library);
        }
        new LibraryApp(library, storage, new Scanner(System.in)).run();
    }
}
