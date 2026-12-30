package edu.itc.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private final LocalDate returnedOn; 

    public Loan(LocalDate borrowedOn, LocalDate dueOn) {
        this(borrowedOn, dueOn, null);
    }

    public Loan(LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public boolean isOverdue(LocalDate today) {
        return daysLate(today) > 0;
    }

    public long daysLate(LocalDate today) {
        LocalDate effectiveDate = (returnedOn != null) ? returnedOn : today;
        long days = ChronoUnit.DAYS.between(dueOn, effectiveDate);
        return Math.max(0, days);
    }

    public LocalDate borrowedOn() {
        return borrowedOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    public LocalDate returnedOn() {
        return returnedOn;
    }
}