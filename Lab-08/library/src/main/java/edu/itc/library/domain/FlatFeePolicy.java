package edu.itc.library.domain;

import java.math.BigDecimal;

public class FlatFeePolicy extends FeePolicy {
    private static final Money FLAT_FEE = Money.of("5.00");
    private static final Money NO_CAP = new Money(BigDecimal.valueOf(Long.MAX_VALUE), "EUR");

    @Override
    protected Money fee(long daysLate) {
        return FLAT_FEE;
    }

    @Override
    protected Money cap() {
        return NO_CAP;
    }
}