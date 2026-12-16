package pe.test.exchange.infrastructure.persistence;

import org.springframework.stereotype.Component;

import pe.test.exchange.domain.model.Exchange;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.model.valueobject.Money;

@Component
public class ExchangePersistenceMapper {
     public ExchangeEntity toEntity(Exchange exchange) {

        ExchangeEntity entity = new ExchangeEntity();

        entity.setId(exchange.getId());

        entity.setSourceAmount(
            exchange.getSourceMoney().amount()
        );

        entity.setSourceCurrency(
            exchange.getSourceMoney().currency().value()
        );

        entity.setTargetAmount(
            exchange.getTargetMoney().amount()
        );

        entity.setTargetCurrency(
            exchange.getTargetMoney().currency().value()
        );

        entity.setExchangeRate(
            exchange.getExchangeRate().rate()
        );

        entity.setCreatedAt(exchange.getCreatedAt());

        return entity;
    }

    public Exchange toDomain(ExchangeEntity entity) {

        return new Exchange(
            entity.getId(),
            new Money(
                entity.getSourceAmount(),
                new CurrencyCode(entity.getSourceCurrency())
            ),
            new Money(
                entity.getTargetAmount(),
                new CurrencyCode(entity.getTargetCurrency())
            ),
            new ExchangeRate(entity.getExchangeRate()),
            entity.getCreatedAt()
        );
    }
}
