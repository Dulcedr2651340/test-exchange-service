package pe.test.exchange.domain.model.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.exception.InvalidCurrencyException;

public class CurrencyCodeTest {
     @Test
    void shouldAcceptValidCurrency() {
        CurrencyCode currency = new CurrencyCode("USD");
        assertEquals("USD", currency.value());
    }

    @Test
    void shouldConvertCurrencyToUpperCase() {
        CurrencyCode currency = new CurrencyCode("usd");
        assertEquals("USD", currency.value());
    }

    @Test
    void shouldRejectInvalidCurrencyLength() {
        assertThrows(InvalidCurrencyException.class,
            () -> new CurrencyCode("US"));
    }

    @Test
    void shouldRejectNumericCurrency() {
        assertThrows(InvalidCurrencyException.class,
            () -> new CurrencyCode("123"));
    }

    @Test
    void shouldRejectEmptyCurrency() {
        assertThrows(InvalidCurrencyException.class,
            () -> new CurrencyCode(""));
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThrows(InvalidCurrencyException.class,
            () -> new CurrencyCode(null));
    }

    @Test
    void shouldRejectUnknownCurrency() {
        assertThrows(InvalidCurrencyException.class,
        () -> new CurrencyCode("XYZ"));
    }
}
