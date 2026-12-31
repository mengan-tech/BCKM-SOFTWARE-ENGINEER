package edu.itc.library.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
public class Loan {
    @Id
    private UUID id;

    @ManyToOne
    private Member member;

    @ManyToOne
    private Copy copy;

    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    protected Loan() {}

    public Loan(LocalDate borrowedOn, LocalDate dueOn) {
        this(borrowedOn, dueOn, null);
    }

    public Loan(LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.id = UUID.randomUUID();
        this.member = null;
        this.copy = null;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = returnedOn;
    }

    public Loan(UUID id, Member member, Copy copy, LocalDate borrowedOn, LocalDate dueOn) {
        this.id = id;
        this.member = member;
        this.copy = copy;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.returnedOn = null;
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

    public UUID id() {
        return id;
    }

    public Member member() {
        return member;
    }

    public Copy copy() {
        return copy;
    }

    public void markReturned(LocalDate returnedOn) {
        this.returnedOn = returnedOn;
    }
}