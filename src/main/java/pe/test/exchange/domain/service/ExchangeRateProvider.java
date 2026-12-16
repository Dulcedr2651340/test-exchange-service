package pe.test.exchange.domain.service;

import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;

public interface ExchangeRateProvider {
    
        ExchangeRate getExchangeRate(
        CurrencyCode sourceCurrency,
        CurrencyCode targetCurrency
    );
}
