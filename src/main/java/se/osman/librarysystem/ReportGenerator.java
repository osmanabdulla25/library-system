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
}
