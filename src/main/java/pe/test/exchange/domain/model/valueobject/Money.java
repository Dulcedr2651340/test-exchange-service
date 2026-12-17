package pe.test.exchange.domain.model.valueobject;

import java.math.BigDecimal;

import pe.test.exchange.domain.exception.InvalidAmountException;
import pe.test.exchange.domain.exception.InvalidCurrencyException;

public record Money(BigDecimal amount, CurrencyCode currency) {

    public Money{
        
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("El monto debe ser mayor a cero");
        }

        if(currency == null){
            throw new InvalidCurrencyException("La moneda es obligatoria");
        }
        if (!DecimalPrecision.fits(amount)) {
            throw new InvalidAmountException("Valor fuera de la precisión admitida");
        }
    }
}
