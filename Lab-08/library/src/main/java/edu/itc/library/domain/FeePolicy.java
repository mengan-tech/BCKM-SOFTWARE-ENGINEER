package edu.itc.library.domain;

import java.time.LocalDate;

public abstract class FeePolicy {
    public final Money compute(Loan loan, LocalDate today) {
        long daysLate = loan.daysLate(today);
        if (daysLate <= 0) return Money.ZERO;
        return Money.min(fee(daysLate), cap());
    }

    protected abstract Money fee(long daysLate);

    protected abstract Money cap();
}