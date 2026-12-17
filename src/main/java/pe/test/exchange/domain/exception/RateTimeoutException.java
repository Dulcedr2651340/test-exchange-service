package pe.test.exchange.domain.exception;

public class RateTimeoutException extends ExchangeRateUnavailableException {
    public RateTimeoutException() {
        super("Tiempo de espera agotado", null);
    }
}
