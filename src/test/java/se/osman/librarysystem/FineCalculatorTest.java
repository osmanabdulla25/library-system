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
}
