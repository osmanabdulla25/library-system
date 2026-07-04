package se.osman.librarysystem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Calculates late fees: a fixed fee per overdue day, capped at a maximum amount.
 */
public class FineCalculator {
    public static final BigDecimal DEFAULT_DAILY_FEE = new BigDecimal("5.00");
    public static final BigDecimal DEFAULT_MAX_FINE = new BigDecimal("200.00");

    private final BigDecimal dailyFee;
    private final BigDecimal maxFine;

    public FineCalculator() {
        this(DEFAULT_DAILY_FEE, DEFAULT_MAX_FINE);
    }

    public FineCalculator(BigDecimal dailyFee, BigDecimal maxFine) {
        Objects.requireNonNull(dailyFee, "dailyFee");
        Objects.requireNonNull(maxFine, "maxFine");
        if (dailyFee.signum() < 0 || maxFine.signum() < 0) {
            throw new IllegalArgumentException("fees must not be negative");
        }
        this.dailyFee = dailyFee.setScale(2, RoundingMode.HALF_UP);
        this.maxFine = maxFine.setScale(2, RoundingMode.HALF_UP);
    }

    /** Fine for the given number of overdue days, never more than the cap. */
    public BigDecimal calculate(long daysOverdue) {
        if (daysOverdue <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal fine = dailyFee.multiply(BigDecimal.valueOf(daysOverdue));
        return fine.min(maxFine);
    }

    /** Fine for a loan as of {@code today} (or its return date if returned). */
    public BigDecimal calculate(Loan loan, LocalDate today) {
        return calculate(loan.daysOverdue(today));
    }

    public BigDecimal getDailyFee() {
        return dailyFee;
    }

    public BigDecimal getMaxFine() {
        return maxFine;
    }
}
