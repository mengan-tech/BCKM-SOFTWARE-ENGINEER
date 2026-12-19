package edu.itc.shop.util;

import edu.itc.shop.domain.Money;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MoneyFormatterSpyTest {

    @Spy
    MoneyFormatter formatter = new MoneyFormatter(Locale.GERMANY);

    @Test
    void formatsRealAmountThenUsesStubbedZero() {
        String realFormatted = formatter.format(Money.of("49.90"));
        // Normalize non-breaking space (\u00A0) if Java's NumberFormat inserts one
        assertThat(realFormatted.replace('\u00A0', ' ')).isEqualTo("49,90 €");

        doReturn("n/a").when(formatter).format(Money.ZERO);

        assertThat(formatter.format(Money.ZERO)).isEqualTo("n/a");
        verify(formatter, times(2)).format(any(Money.class));
    }

    @Test
    void formatsZeroNormallyWhenNotStubbed() {
        String zeroFormatted = formatter.format(Money.ZERO);
        assertThat(zeroFormatted.replace('\u00A0', ' ')).isEqualTo("0,00 €");
        verify(formatter, times(1)).format(Money.ZERO);
    }
}