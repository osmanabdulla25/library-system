package se.osman.librarysystem;

import static se.osman.librarysystem.Assert.assertEquals;
import static se.osman.librarysystem.Assert.assertFalse;
import static se.osman.librarysystem.Assert.assertTrue;
import static se.osman.librarysystem.Assert.test;

public class IsbnValidatorTest {

    private static void acceptsValidIsbn10() {
        assertTrue(IsbnValidator.isValidIsbn10("0306406152"), "0306406152 should be valid");
        assertTrue(IsbnValidator.isValidIsbn10("0-201-61622-X"), "X check digit should be accepted");
    }

    private static void rejectsInvalidIsbn10() {
        assertFalse(IsbnValidator.isValidIsbn10("0306406153"), "wrong check digit");
        assertFalse(IsbnValidator.isValidIsbn10("030640615"), "too short");
        assertFalse(IsbnValidator.isValidIsbn10("X306406152"), "X only allowed last");
    }

    private static void validatesIsbn13() {
        assertTrue(IsbnValidator.isValidIsbn13("978-0-306-40615-7"), "hyphenated ISBN-13");
        assertTrue(IsbnValidator.isValidIsbn13("9780134685991"), "Effective Java");
        assertFalse(IsbnValidator.isValidIsbn13("9780306406158"), "wrong check digit");
        assertFalse(IsbnValidator.isValidIsbn13("978030640615A"), "letters are not allowed");
    }

    private static void normalizesInput() {
        assertEquals("080442957X", IsbnValidator.normalize(" 0-8044-2957-x "));
        assertEquals("", IsbnValidator.normalize(null));
        assertFalse(IsbnValidator.isValid(null), "null is never valid");
        assertTrue(IsbnValidator.isValid("080442957X"), "isValid accepts ISBN-10");
    }

    public static void run() {
        System.out.println("IsbnValidatorTest");
        test("accepts valid ISBN-10", IsbnValidatorTest::acceptsValidIsbn10);
        test("rejects invalid ISBN-10", IsbnValidatorTest::rejectsInvalidIsbn10);
        test("validates ISBN-13", IsbnValidatorTest::validatesIsbn13);
        test("normalizes input", IsbnValidatorTest::normalizesInput);
    }
}
