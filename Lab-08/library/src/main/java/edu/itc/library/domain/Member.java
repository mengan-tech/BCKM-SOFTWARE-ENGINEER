package edu.itc.library.domain;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Transient;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Member {
    @Id
    private UUID id;

    private String name;

    @Embedded
    private Email email;

    @Transient
    private final List<Loan> activeLoans = new ArrayList<>();

    protected Member() {}

    protected Member(String name, Email email) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.email = email;
    }

    public abstract int maxLoans();
    public abstract int loanPeriodDays();

    public boolean canBorrow() {
        return activeLoans.size() < maxLoans();
    }

    public List<Loan> activeLoans() {
        return List.copyOf(activeLoans);
    }

    public BorrowResult borrow(Copy copy, LocalDate today) {
        if (!canBorrow()) {
            return new Rejected("loan limit " + maxLoans() + " reached");
        }
        if (copy.status() != CopyStatus.AVAILABLE) {
            return new Rejected("copy not available");
        }

        Loan loan = new Loan(
            UUID.randomUUID(),
            this,
            copy,
            today,
            today.plusDays(loanPeriodDays())
        );
        copy.markOnLoan();
        activeLoans.add(loan);
        return new Borrowed(loan);
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }
}