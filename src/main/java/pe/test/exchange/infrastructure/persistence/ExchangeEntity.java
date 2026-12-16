package pe.test.exchange.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exchanges")
@Getter
@Setter
@NoArgsConstructor
public class ExchangeEntity {
    
    @Id
    private UUID id;

    @Column(nullable = false, precision = 38, scale = 18)
    private BigDecimal sourceAmount;

    @Column(nullable = false, length = 3)
    private String sourceCurrency;

    @Column(nullable = false, length = 3)
    private String targetCurrency;

    @Column(nullable = false, precision = 38, scale = 18)
    private BigDecimal exchangeRate;

    @Column(nullable = false, precision = 38, scale = 18)
    private BigDecimal targetAmount;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
