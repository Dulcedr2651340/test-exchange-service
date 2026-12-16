package pe.test.exchange.domain.model.valueobject;

import java.util.Currency;
import java.util.Locale;

import pe.test.exchange.domain.exception.InvalidCurrencyException;

public record CurrencyCode(String value) {

    public CurrencyCode{
        
        if(value == null || value.isBlank()){
            throw new InvalidCurrencyException("El código de moneda es obligatorio");
        }

        value = value.strip();

        if(!value.matches("[a-zA-Z]{3}")){
            throw new InvalidCurrencyException(
                "El código de moneda debe contener exactamente tres letras"
            );           
        }
        value = value.toUpperCase(Locale.ROOT);

        try {
                Currency.getInstance(value);
            } catch (IllegalArgumentException e) {
                throw new InvalidCurrencyException(
                "Código de moneda inválido: " + value
            );
        }
    }
} 