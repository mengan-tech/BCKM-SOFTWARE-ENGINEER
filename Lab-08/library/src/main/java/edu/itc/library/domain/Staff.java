package edu.itc.library.domain;

public class Staff extends Member {
    private final String department;

    public Staff(String name, Email email, String department) {
        super(name, email);
        this.department = department;
    }

    @Override
    public int maxLoans() {
        return 10;
    }

    @Override
    public int loanPeriodDays() {
        return 30;
    }

    public String department() {
        return department;
    }
}