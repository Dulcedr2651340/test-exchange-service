package pe.test.exchange.domain.model.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.exception.InvalidExchangeRateException;

public class ExchangeRateTest {
     @Test
    void shouldAcceptValidExchangeRate() {
        ExchangeRate exchangeRate =
                new ExchangeRate(new BigDecimal("3.70"));

        assertEquals(new BigDecimal("3.70"), exchangeRate.rate());
    }

    @Test
    void shouldRejectNegativeExchangeRate() {
        assertThrows(
                InvalidExchangeRateException.class,
                () -> new ExchangeRate(new BigDecimal("-3.70"))
        );
    }

    @Test
    void shouldRejectZeroExchangeRate() {
        assertThrows(
                InvalidExchangeRateException.class,
                () -> new ExchangeRate(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectNullExchangeRate() {
        assertThrows(
                InvalidExchangeRateException.class,
                () -> new ExchangeRate(null)
        );
    }
}
