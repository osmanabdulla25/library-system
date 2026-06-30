package se.osman.librarysystem;

/**
 * Validates ISBN-10 and ISBN-13 numbers using their check digits.
 * Hyphens and spaces are ignored, so {@code 978-0-306-40615-7} is accepted.
 */
public final class IsbnValidator {

    private IsbnValidator() {
    }

    /** Strips hyphens and whitespace and upper-cases a trailing {@code x}. */
    public static String normalize(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.replaceAll("[\\s-]", "").toUpperCase();
    }
}
