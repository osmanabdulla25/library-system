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
}
