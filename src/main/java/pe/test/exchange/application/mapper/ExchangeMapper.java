package pe.test.exchange.application.mapper;

import org.springframework.stereotype.Component;

import pe.test.exchange.application.dto.ExchangeRequest;
import pe.test.exchange.application.dto.ExchangeResponse;
import pe.test.exchange.domain.model.Exchange;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.Money;

@Component
public class ExchangeMapper {
    
     public Money toSourceMoney(ExchangeRequest request) {
        return new Money(
            request.monto(),
            new CurrencyCode(request.monedaOrigen())
        );
    }

    public CurrencyCode toTargetCurrency(ExchangeRequest request) {
        return new CurrencyCode(request.monedaDestino());
    }

    public ExchangeResponse toResponse(Exchange exchange) {
        return new ExchangeResponse(
            exchange.getSourceMoney().amount(),
            exchange.getTargetMoney().amount(),
            exchange.getSourceMoney().currency().value(),
            exchange.getTargetMoney().currency().value(),
            exchange.getExchangeRate().rate()
        );
    }
}
