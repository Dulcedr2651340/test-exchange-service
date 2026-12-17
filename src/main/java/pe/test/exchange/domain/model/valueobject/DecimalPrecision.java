package pe.test.exchange.domain.model.valueobject;

import java.math.BigDecimal;

final class DecimalPrecision {
    private DecimalPrecision() {}

    static boolean fits(BigDecimal value) {
        BigDecimal exact = value.stripTrailingZeros();
        return exact.scale() <= 18 && (long) exact.precision() - exact.scale() <= 20;
    }
}
