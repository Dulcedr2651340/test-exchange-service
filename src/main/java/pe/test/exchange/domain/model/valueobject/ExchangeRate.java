package pe.test.exchange.domain.model.valueobject;

import java.math.BigDecimal;

import pe.test.exchange.domain.exception.InvalidExchangeRateException;

public record ExchangeRate(BigDecimal rate) {
    public ExchangeRate{

        if(rate == null || rate.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidExchangeRateException("No puede ser cero o negativo");
        }
        if (!DecimalPrecision.fits(rate)) {
            throw new InvalidExchangeRateException("Valor fuera de la precisión admitida");
        }
    }
}
