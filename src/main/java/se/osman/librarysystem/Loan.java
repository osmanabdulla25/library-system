package se.osman.librarysystem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Optional;

/**
 * A single loan of one copy of a book to a member.
 */
public class Loan {
    private final Book book;
    private final Member member;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public Loan(Book book, Member member, LocalDate loanDate, LocalDate dueDate) {
        this.book = Objects.requireNonNull(book, "book");
        this.member = Objects.requireNonNull(member, "member");
        this.loanDate = Objects.requireNonNull(loanDate, "loanDate");
        this.dueDate = Objects.requireNonNull(dueDate, "dueDate");
        if (dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException("due date cannot be before loan date");
        }
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Optional<LocalDate> getReturnDate() {
        return Optional.ofNullable(returnDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    void markReturned(LocalDate date) {
        if (isReturned()) {
            throw new IllegalStateException("Loan is already returned");
        }
        this.returnDate = Objects.requireNonNull(date, "date");
    }

    /**
     * Number of days past the due date. For a returned loan the return date is
     * used, otherwise {@code today}. Never negative.
     */
    public long daysOverdue(LocalDate today) {
        LocalDate end = isReturned() ? returnDate : today;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    @Override
    public String toString() {
        String status = isReturned() ? "returned " + returnDate : "due " + dueDate;
        return String.format("\"%s\" -> %s (%s)", book.getTitle(), member.getName(), status);
    }
}
