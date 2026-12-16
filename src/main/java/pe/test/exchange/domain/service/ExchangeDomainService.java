package pe.test.exchange.domain.service;

import java.math.BigDecimal;

import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.model.valueobject.Money;

public class ExchangeDomainService {
    public Money convert(
        Money sourceMoney,
        CurrencyCode targetCurrency,
        ExchangeRate exchangeRate
    ) {
        BigDecimal convertedAmount = sourceMoney.amount()
                .multiply(exchangeRate.rate());

        return new Money(convertedAmount, targetCurrency);
    }
}
