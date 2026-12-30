package edu.itc.library.domain;

import java.util.ArrayList;
import java.util.List;

public abstract class Member {
    private final String name;
    private final Email email;
    private final List<Loan> activeLoans = new ArrayList<>();

    protected Member(String name, Email email) {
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

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }
}