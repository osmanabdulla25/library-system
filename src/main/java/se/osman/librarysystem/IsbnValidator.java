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

    /**
     * ISBN-10: the digits weighted 10 down to 1 must sum to a multiple of 11.
     * The last character may be {@code X}, meaning 10.
     */
    public static boolean isValidIsbn10(String isbn) {
        String s = normalize(isbn);
        if (!s.matches("\\d{9}[\\dX]")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char c = s.charAt(i);
            int value = (c == 'X') ? 10 : c - '0';
            sum += (10 - i) * value;
        }
        return sum % 11 == 0;
    }

    /**
     * ISBN-13: the digits weighted alternately 1 and 3 must sum to a multiple of 10.
     */
    public static boolean isValidIsbn13(String isbn) {
        String s = normalize(isbn);
        if (!s.matches("\\d{13}")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            int digit = s.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }

    /** Returns true if the value is a valid ISBN-10 or ISBN-13. */
    public static boolean isValid(String isbn) {
        return isValidIsbn10(isbn) || isValidIsbn13(isbn);
    }
}
