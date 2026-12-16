package pe.test.exchange.application.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import pe.test.exchange.application.dto.ExchangeRequest;
import pe.test.exchange.application.dto.ExchangeResponse;
import pe.test.exchange.application.mapper.ExchangeMapper;
import pe.test.exchange.domain.model.Exchange;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.model.valueobject.Money;
import pe.test.exchange.domain.repository.ExchangeRepository;
import pe.test.exchange.domain.service.ExchangeDomainService;
import pe.test.exchange.domain.service.ExchangeRateProvider;

@Service
@RequiredArgsConstructor
public class ExchangeApplicationService {
    private final ExchangeRepository exchangeRepository;
    private final ExchangeRateProvider exchangeRateProvider;
    private final ExchangeDomainService exchangeDomainService;
    private final ExchangeMapper mapper;

    public ExchangeResponse convert(ExchangeRequest request) {

        Money sourceMoney = mapper.toSourceMoney(request);

        CurrencyCode targetCurrency = mapper.toTargetCurrency(request);

        ExchangeRate exchangeRate = exchangeRateProvider.getExchangeRate(
            sourceMoney.currency(),
            targetCurrency
        );

        Money targetMoney = exchangeDomainService.convert(
            sourceMoney,
            targetCurrency,
            exchangeRate
        );

        Exchange exchange = new Exchange(
            UUID.randomUUID(),
            sourceMoney,
            targetMoney,
            exchangeRate,
            LocalDateTime.now()
        );

        Exchange savedExchange = exchangeRepository.save(exchange);

        return mapper.toResponse(savedExchange);
    }
}
