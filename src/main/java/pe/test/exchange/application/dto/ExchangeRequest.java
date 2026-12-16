package pe.test.exchange.application.dto;

import java.math.BigDecimal;

public record ExchangeRequest(
    BigDecimal monto,
    String monedaOrigen,
    String monedaDestino
) {
}