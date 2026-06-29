package se.osman.librarysystem;

/**
 * Thrown when a member tries to borrow a book that has no free copies,
 * or whose free copies are held for members earlier in the reservation queue.
 */
public class BookNotAvailableException extends Exception {
    private final transient Book book;

    public BookNotAvailableException(Book book) {
        super("\"" + book.getTitle() + "\" is not available right now");
        this.book = book;
    }

    public Book getBook() {
        return book;
    }
}
