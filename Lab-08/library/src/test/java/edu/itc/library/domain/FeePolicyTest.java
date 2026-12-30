package edu.itc.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeePolicyTest {
    private final FeePolicy dailyPolicy = new DailyFeePolicy();
    private final FeePolicy flatPolicy = new FlatFeePolicy();
    private final LocalDate dueOn = LocalDate.of(2026, 1, 1);
    private final LocalDate borrowedOn = dueOn.minusDays(14);

    @Test
    void dailyPolicyChargesOneFiftyWhenThreeDaysLate() {
        Loan loan = new Loan(borrowedOn, dueOn);
        LocalDate today = dueOn.plusDays(3);

        assertEquals(Money.of("1.50"), dailyPolicy.compute(loan, today));
    }

    @Test
    void flatPolicyChargesFiveWhenThreeDaysLate() {
        Loan loan = new Loan(borrowedOn, dueOn);
        LocalDate today = dueOn.plusDays(3);

        assertEquals(Money.of("5.00"), flatPolicy.compute(loan, today));
    }

    @Test
    void dailyPolicyCapsFineAtTwentyWhenHundredDaysLate() {
        Loan loan = new Loan(borrowedOn, dueOn);
        LocalDate today = dueOn.plusDays(100);

        assertEquals(Money.of("20.00"), dailyPolicy.compute(loan, today));
    }

    @Test
    void bothPoliciesChargeZeroWhenReturnedOnTime() {
        Loan loan = new Loan(borrowedOn, dueOn, dueOn);
        LocalDate today = dueOn.plusDays(10);

        assertEquals(Money.ZERO, dailyPolicy.compute(loan, today));
        assertEquals(Money.ZERO, flatPolicy.compute(loan, today));
    }
}