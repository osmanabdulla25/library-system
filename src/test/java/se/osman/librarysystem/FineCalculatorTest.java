package se.osman.librarysystem;

import static se.osman.librarysystem.Assert.assertEquals;
import static se.osman.librarysystem.Assert.assertThrows;
import static se.osman.librarysystem.Assert.test;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FineCalculatorTest {

    private static void chargesDailyFee() {
        FineCalculator calc = new FineCalculator(new BigDecimal("5"), new BigDecimal("200"));
        assertEquals(new BigDecimal("0.00"), calc.calculate(0));
        assertEquals(new BigDecimal("15.00"), calc.calculate(3));
    }

    private static void capsFineAtMaximum() {
        FineCalculator calc = new FineCalculator(new BigDecimal("5"), new BigDecimal("50"));
        assertEquals(new BigDecimal("50.00"), calc.calculate(10));
        assertEquals(new BigDecimal("50.00"), calc.calculate(365));
        assertThrows(IllegalArgumentException.class,
                () -> new FineCalculator(new BigDecimal("-1"), BigDecimal.TEN));
    }

    private static void calculatesFineForLoan() {
        Book book = new Book("9780306406157", "Test Book", "Author", 2000, 1);
        Member member = new Member("M1", "Anna", "anna@example.com");
        LocalDate loanDate = LocalDate.of(2026, 3, 1);
        Loan loan = new Loan(book, member, loanDate, loanDate.plusDays(14));
        FineCalculator calc = new FineCalculator();
        assertEquals(new BigDecimal("0.00"), calc.calculate(loan, loanDate.plusDays(14)));
        assertEquals(new BigDecimal("20.00"), calc.calculate(loan, loanDate.plusDays(18)));
        loan.markReturned(loanDate.plusDays(16));
        assertEquals(new BigDecimal("10.00"), calc.calculate(loan, loanDate.plusDays(30)));
    }

    public static void run() {
        System.out.println("FineCalculatorTest");
        test("charges daily fee", FineCalculatorTest::chargesDailyFee);
        test("caps fine at maximum", FineCalculatorTest::capsFineAtMaximum);
        test("calculates fine for loan", FineCalculatorTest::calculatesFineForLoan);
    }
}
