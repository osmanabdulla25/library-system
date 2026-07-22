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
}
