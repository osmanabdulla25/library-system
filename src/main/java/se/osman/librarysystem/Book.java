package se.osman.librarysystem;

import java.util.Objects;

/**
 * A book title held by the library. A single {@code Book} can have several
 * physical copies, of which some may currently be on loan.
 */
public class Book {
    private final String isbn;
    private final String title;
    private final String author;
    private final int year;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, int year, int copies) {
        if (copies < 0) {
            throw new IllegalArgumentException("copies must not be negative");
        }
        this.isbn = Objects.requireNonNull(isbn, "isbn");
        this.title = Objects.requireNonNull(title, "title");
        this.author = Objects.requireNonNull(author, "author");
        this.year = year;
        this.totalCopies = copies;
        this.availableCopies = copies;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    /** Marks one copy as lent out. */
    void checkOut() {
        if (!isAvailable()) {
            throw new IllegalStateException("No copies of " + title + " left");
        }
        availableCopies--;
    }

    /** Marks one copy as returned to the shelf. */
    void checkIn() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies of " + title + " are already in");
        }
        availableCopies++;
    }

    void addCopies(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("count must be positive");
        }
        totalCopies += count;
        availableCopies += count;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Book other && isbn.equals(other.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s - \"%s\" by %s (%d) [%d/%d available]",
                isbn, title, author, year, availableCopies, totalCopies);
    }
}
