package se.osman.librarysystem;

/**
 * Runs every test class and exits with status 1 if any test failed.
 */
public class TestRunner {

    public static void main(String[] args) {
        IsbnValidatorTest.run();
        FineCalculatorTest.run();
        LibraryTest.run();
        CsvStorageTest.run();
        ReportGeneratorTest.run();

        Assert.printSummary();
        if (Assert.failedCount() > 0) {
            System.exit(1);
        }
    }
}
