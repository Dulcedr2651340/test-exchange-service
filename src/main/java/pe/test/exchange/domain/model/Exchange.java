package pe.test.exchange.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.model.valueobject.Money;

@Getter
public class Exchange {
    
    private final UUID id;
    private final Money sourceMoney;
    private final Money targetMoney;
    private final ExchangeRate exchangeRate;
    private final LocalDateTime createdAt;

        public Exchange(
        UUID id,
        Money sourceMoney,
        Money targetMoney,
        ExchangeRate exchangeRate,
        LocalDateTime createdAt
    ) {
        this.id = id;
        this.sourceMoney = sourceMoney;
        this.targetMoney = targetMoney;
        this.exchangeRate = exchangeRate;
        this.createdAt = createdAt;
    }
}
