package edu.itc.library.domain;

public sealed interface BorrowResult permits Borrowed, Rejected {}

record Borrowed(Loan loan) implements BorrowResult {}

record Rejected(String reason) implements BorrowResult {}