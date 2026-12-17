package pe.test.exchange.domain.exception;

public class UnsupportedCurrencyException extends InvalidExchangeRateException {
    public UnsupportedCurrencyException() {
        super("Moneda no soportada");
    }
}
