package se.osman.librarysystem;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds simple text reports from the library's loan history.
 */
public class ReportGenerator {
    private final Library library;
    private final FineCalculator fineCalculator;

    public ReportGenerator(Library library, FineCalculator fineCalculator) {
        this.library = library;
        this.fineCalculator = fineCalculator;
    }

    /**
     * Books ordered by how many times they have been borrowed, most popular first.
     * Ties are broken by title.
     */
    public Map<Book, Long> mostBorrowedBooks(int limit) {
        Map<Book, Long> counts = library.getLoans().stream()
                .collect(Collectors.groupingBy(Loan::getBook, Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Book, Long>comparingByValue().reversed()
                        .thenComparing(e -> e.getKey().getTitle()))
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

    public String mostBorrowedReport(int limit) {
        Map<Book, Long> top = mostBorrowedBooks(limit);
        if (top.isEmpty()) {
            return "No loans yet.";
        }
        StringBuilder sb = new StringBuilder("Most borrowed books:\n");
        int rank = 1;
        for (Map.Entry<Book, Long> e : top.entrySet()) {
            sb.append(String.format("%2d. %-35s %d loan(s)%n", rank++, e.getKey().getTitle(), e.getValue()));
        }
        return sb.toString();
    }

    /** Lists overdue loans with the number of days late and the current fine. */
    public String overdueReport(LocalDate date) {
        List<Loan> overdue = library.overdueLoans(date);
        if (overdue.isEmpty()) {
            return "No overdue loans.";
        }
        StringBuilder sb = new StringBuilder("Overdue loans as of " + date + ":\n");
        overdue.stream()
                .sorted(Comparator.comparing((Loan l) -> l.getMember().getName()).thenComparing(Loan::getDueDate))
                .forEach(l -> sb.append(String.format("  %-20s %-30s %3d day(s) late, fine %s kr%n",
                        l.getMember().getName(), l.getBook().getTitle(),
                        l.daysOverdue(date), fineCalculator.calculate(l, date))));
        return sb.toString();
    }
}
