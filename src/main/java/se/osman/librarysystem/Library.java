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

    /**
     * Adds a book to the catalogue. If a book with the same ISBN already exists,
     * its copies are added to the existing entry instead.
     *
     * @throws IllegalArgumentException if the ISBN is not valid
     */
    public Book addBook(Book book) {
        if (!IsbnValidator.isValid(book.getIsbn())) {
            throw new IllegalArgumentException("Invalid ISBN: " + book.getIsbn());
        }
        String key = IsbnValidator.normalize(book.getIsbn());
        Book existing = books.get(key);
        if (existing != null) {
            if (book.getTotalCopies() > 0) {
                existing.addCopies(book.getTotalCopies());
            }
            return existing;
        }
        books.put(key, book);
        return book;
    }

    public Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(books.get(IsbnValidator.normalize(isbn)));
    }

    public List<Book> getBooks() {
        return List.copyOf(books.values());
    }

    private Book requireBook(String isbn) {
        return findBook(isbn).orElseThrow(() -> new NoSuchElementException("No book with ISBN " + isbn));
    }

    /**
     * Removes a book from the catalogue. Books with copies on loan cannot be removed.
     */
    public void removeBook(String isbn) {
        Book book = requireBook(isbn);
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new IllegalStateException("Cannot remove \"" + book.getTitle() + "\" while copies are on loan");
        }
        books.remove(IsbnValidator.normalize(isbn));
        reservations.remove(IsbnValidator.normalize(isbn));
    }

    public void registerMember(Member member) {
        if (members.containsKey(member.getId())) {
            throw new IllegalArgumentException("Member id already in use: " + member.getId());
        }
        members.put(member.getId(), member);
    }

    public Optional<Member> findMember(String id) {
        return Optional.ofNullable(members.get(id));
    }

    public List<Member> getMembers() {
        return List.copyOf(members.values());
    }

    private Member requireMember(String id) {
        return findMember(id).orElseThrow(() -> new NoSuchElementException("No member with id " + id));
    }

    /**
     * Puts a member in the reservation queue for a book. Only books without free
     * copies can be reserved, and a member can only be in the queue once.
     *
     * @return the member's position in the queue, starting at 1
     */
    public int reserve(String memberId, String isbn) {
        Member member = requireMember(memberId);
        Book book = requireBook(isbn);
        if (book.isAvailable()) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is available, borrow it instead");
        }
        Deque<Member> queue = reservations.computeIfAbsent(IsbnValidator.normalize(isbn), k -> new ArrayDeque<>());
        if (queue.contains(member)) {
            throw new IllegalStateException(member.getName() + " has already reserved this book");
        }
        queue.addLast(member);
        return queue.size();
    }

    /** Members waiting for the book, first in line first. */
    public List<Member> getReservationQueue(String isbn) {
        return List.copyOf(reservations.getOrDefault(IsbnValidator.normalize(isbn), new ArrayDeque<>()));
    }

    public boolean cancelReservation(String memberId, String isbn) {
        Deque<Member> queue = reservations.get(IsbnValidator.normalize(isbn));
        return queue != null && queue.remove(requireMember(memberId));
    }

    /**
     * Lends a copy of a book to a member for {@link #LOAN_PERIOD_DAYS} days.
     * Free copies are held for members in the reservation queue, in order.
     */
    public Loan borrow(String memberId, String isbn) throws BookNotAvailableException, LoanLimitExceededException {
        Member member = requireMember(memberId);
        Book book = requireBook(isbn);
        if (activeLoanCount(member) >= member.getMaxLoans()) {
            throw new LoanLimitExceededException(member);
        }
        Deque<Member> queue = reservations.getOrDefault(IsbnValidator.normalize(isbn), new ArrayDeque<>());
        int position = new ArrayList<>(queue).indexOf(member);
        int copiesHeldForOthers = position >= 0 ? position : queue.size();
        if (book.getAvailableCopies() <= copiesHeldForOthers) {
            throw new BookNotAvailableException(book);
        }
        queue.remove(member);
        book.checkOut();
        LocalDate today = today();
        Loan loan = new Loan(book, member, today, today.plusDays(LOAN_PERIOD_DAYS));
        loans.add(loan);
        return loan;
    }

    private long activeLoanCount(Member member) {
        return loans.stream().filter(l -> !l.isReturned() && l.getMember().equals(member)).count();
    }

    /**
     * Registers the return of a book borrowed by a member.
     *
     * @return the closed loan
     */
    public Loan returnBook(String memberId, String isbn) {
        Member member = requireMember(memberId);
        Book book = requireBook(isbn);
        Loan loan = loans.stream()
                .filter(l -> !l.isReturned() && l.getMember().equals(member) && l.getBook().equals(book))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(member.getName() + " has not borrowed " + book.getTitle()));
        loan.markReturned(today());
        book.checkIn();
        return loan;
    }

    /** The member first in line for a book, if anyone is waiting. */
    public Optional<Member> nextInQueue(String isbn) {
        return Optional.ofNullable(reservations.getOrDefault(IsbnValidator.normalize(isbn), new ArrayDeque<>()).peekFirst());
    }

    /** All loans ever made, including returned ones. */
    public List<Loan> getLoans() {
        return List.copyOf(loans);
    }

    public List<Loan> activeLoans() {
        return loans.stream().filter(l -> !l.isReturned()).toList();
    }

    public List<Loan> loansFor(String memberId) {
        Member member = requireMember(memberId);
        return loans.stream().filter(l -> !l.isReturned() && l.getMember().equals(member)).toList();
    }

    public List<Loan> overdueLoans(LocalDate date) {
        return loans.stream()
                .filter(l -> l.isOverdue(date))
                .sorted(Comparator.comparing(Loan::getDueDate))
                .toList();
    }

    public List<Loan> overdueLoans() {
        return overdueLoans(today());
    }

    public List<Book> searchByTitle(String query) {
        return search(query, Book::getTitle);
    }

    public List<Book> searchByAuthor(String query) {
        return search(query, Book::getAuthor);
    }

    /** Looks up a book by ISBN, ignoring hyphens and spaces. */
    public Optional<Book> searchByIsbn(String isbn) {
        return findBook(isbn);
    }

    private List<Book> search(String query, Function<Book, String> field) {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return books.values().stream()
                .filter(b -> field.apply(b).toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Comparator.comparing(Book::getTitle))
                .toList();
    }

    /** Sum of the current fines for a member's unreturned overdue loans. */
    public BigDecimal totalFineFor(String memberId, FineCalculator calculator, LocalDate date) {
        return loansFor(memberId).stream()
                .map(l -> calculator.calculate(l, date))
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
