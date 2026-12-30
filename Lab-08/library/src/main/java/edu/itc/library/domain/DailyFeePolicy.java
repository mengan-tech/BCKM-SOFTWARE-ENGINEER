package edu.itc.library.domain;

public class DailyFeePolicy extends FeePolicy {
    private static final Money DAILY_RATE = Money.of("0.50");
    private static final Money CAP = Money.of("20.00");

    @Override
    protected Money fee(long daysLate) {
        return DAILY_RATE.times(daysLate);
    }

    @Override
    protected Money cap() {
        return CAP;
    }
}