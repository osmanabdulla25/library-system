package se.osman.librarysystem;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;

/**
 * Core service of the system: keeps track of books, members, loans and reservations.
 */
public class Library {
    /** Standard loan period in days. */
    public static final int LOAN_PERIOD_DAYS = 14;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private final Map<String, Deque<Member>> reservations = new HashMap<>();
    private final Clock clock;

    public Library() {
        this(Clock.systemDefaultZone());
    }

    /** Creates a library using the given clock, which makes dates testable. */
    public Library(Clock clock) {
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
