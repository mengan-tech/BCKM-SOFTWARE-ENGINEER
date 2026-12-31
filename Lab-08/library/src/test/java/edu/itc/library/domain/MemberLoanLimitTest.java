package edu.itc.library.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class MemberLoanLimitTest {
    private final LocalDate today = LocalDate.of(2026, 9, 25);

    @Test
    void studentCannotExceedFiveLoans() {
        Member ann = new Student("Ann", new Email("ann@itc.edu"), "S-1001", "CS");
        Book book = new Book("978-0134685991", "Effective Java");

        for (int i = 0; i < 5; i++) {
            assertInstanceOf(Borrowed.class, ann.borrow(book.addCopy("BC-" + i, "A1"), today));
        }

        BorrowResult sixth = ann.borrow(book.addCopy("BC-6", "A1"), today);
        switch (sixth) {
            case Rejected r -> assertEquals("loan limit 5 reached", r.reason());
            case Borrowed b -> fail("sixth loan must be rejected");
        }
    }

    @Test
    void staffMayHoldTenLoans() {
        Member ben = new Staff("Ben", new Email("ben@itc.edu"), "CS");
        Book book = new Book("978-0134685991", "Effective Java");

        for (int i = 0; i < 6; i++) {
            BorrowResult result = ben.borrow(book.addCopy("ST-" + i, "A1"), today);
            switch (result) {
                case Borrowed b -> assertEquals(today.plusDays(30), b.loan().dueOn());
                case Rejected r -> fail("staff should not be rejected at 6 loans: " + r.reason());
            }
        }
    }

    @Test
    void studentDueDateIsFourteenDays() {
        Member ann = new Student("Ann", new Email("ann@itc.edu"), "S-1001", "CS");
        Book book = new Book("978-0134685991", "Effective Java");

        BorrowResult result = ann.borrow(book.addCopy("BC-1", "A1"), today);
        switch (result) {
            case Borrowed b -> assertEquals(today.plusDays(14), b.loan().dueOn());
            case Rejected r -> fail("expected Borrowed, got: " + r.reason());
        }
    }

    @Test
    void copyOnLoanIsRejected() {
        Member ann = new Student("Ann", new Email("ann@itc.edu"), "S-1001", "CS");
        Member cara = new Staff("Cara", new Email("cara@itc.edu"), "Math");
        Book book = new Book("978-0134685991", "Effective Java");
        Copy copy = book.addCopy("BC-SHARED", "B2");

        assertInstanceOf(Borrowed.class, ann.borrow(copy, today));

        BorrowResult second = cara.borrow(copy, today);
        switch (second) {
            case Rejected r -> assertEquals("copy not available", r.reason());
            case Borrowed b -> fail("copy already on loan must be rejected");
        }
    }
}