package pe.test.exchange.domain.model.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.exception.InvalidAmountException;

public class MoneyTest {
     @Test
    void shouldCreateMoneyWithValidAmount() {

        Money money = new Money(
            new BigDecimal("100"),
            new CurrencyCode("USD")
        );

        assertEquals(new BigDecimal("100"), money.amount());
        assertEquals("USD", money.currency().value());
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(InvalidAmountException.class, () ->
            new Money(
                new BigDecimal("-100"),
                new CurrencyCode("USD")
            )
        );
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(InvalidAmountException.class, () ->
            new Money(
                BigDecimal.ZERO,
                new CurrencyCode("USD")
            )
        );
    }

    @Test
    void shouldRejectNullAmount() {

        assertThrows(InvalidAmountException.class, () ->
            new Money(null, new CurrencyCode("USD"))
        );
    }
}
