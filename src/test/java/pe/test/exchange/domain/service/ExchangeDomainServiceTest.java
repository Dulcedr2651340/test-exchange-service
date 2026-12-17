package pe.test.exchange.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.model.valueobject.Money;

public class ExchangeDomainServiceTest {
     private final ExchangeDomainService service =
            new ExchangeDomainService();

    @Test
    void shouldConvertUsdToPen() {

        Money sourceMoney = new Money(
                new BigDecimal("100"),
                new CurrencyCode("USD")
        );

        CurrencyCode targetCurrency = new CurrencyCode("PEN");

        ExchangeRate rate = new ExchangeRate(
                new BigDecimal("3.70")
        );

        Money result = service.convert(
                sourceMoney,
                targetCurrency,
                rate
        );

        assertEquals(
                0,
                new BigDecimal("370").compareTo(result.amount())
        );

        assertEquals("PEN", result.currency().value());
    }

    @Test
    void shouldConvertPenToUsd() {

        Money sourceMoney = new Money(
                new BigDecimal("100"),
                new CurrencyCode("PEN")
        );

        CurrencyCode targetCurrency = new CurrencyCode("USD");

        ExchangeRate rate = new ExchangeRate(
                new BigDecimal("0.27")
        );

        Money result = service.convert(
                sourceMoney,
                targetCurrency,
                rate
        );

        assertEquals(
                0,
                new BigDecimal("27").compareTo(result.amount())
        );

        assertEquals("USD", result.currency().value());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
        "JPY, 2.5, 2", "USD, 1.005, 1.00", "PEN, 1.015, 1.02",
        "KWD, 1.234500000000000001, 1.235"
    })
    void roundsOnlyFinalAmount(String code, BigDecimal rate, BigDecimal expected) {
        Money source = new Money(BigDecimal.ONE, new CurrencyCode("EUR"));
        assertEquals(expected, service.convert(source, new CurrencyCode(code), new ExchangeRate(rate)).amount());
    }
}
