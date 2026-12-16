package pe.test.exchange.application.dto;

import java.math.BigDecimal;

public record ExchangeResponse(
    BigDecimal monto,
    BigDecimal montoConvertido,
    String monedaOrigen,
    String monedaDestino,
    BigDecimal tipoCambio
) {
}
