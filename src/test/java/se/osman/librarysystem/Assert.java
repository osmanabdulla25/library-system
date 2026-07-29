package se.osman.librarysystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A tiny assertion and test-running helper, so the project needs no JUnit.
 */
public final class Assert {

    /** A test body that is allowed to throw checked exceptions. */
    @FunctionalInterface
    public interface Executable {
        void run() throws Exception;
    }

    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    private Assert() {
    }

    /** Runs one named test and records whether it passed. */
    public static void test(String name, Executable body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS " + name);
        } catch (Throwable t) {
            failures.add(name + ": " + t.getMessage());
            System.out.println("  FAIL " + name + " -> " + t);
        }
    }

    public static void fail(String message) {
        throw new AssertionError(message);
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            fail(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            fail("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Asserts that the body throws an exception of the given type and returns it. */
    public static <T extends Throwable> T assertThrows(Class<T> type, Executable body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
            fail("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " to be thrown");
    }

    public static int passedCount() {
        return passed;
    }

    public static int failedCount() {
        return failures.size();
    }

    public static void printSummary() {
        System.out.printf("%n%d passed, %d failed%n", passed, failures.size());
        failures.forEach(f -> System.out.println("  - " + f));
    }
}
