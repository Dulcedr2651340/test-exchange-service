package pe.test.exchange.infrastructure.external;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import feign.FeignException;
import pe.test.exchange.domain.exception.ExchangeRateUnavailableException;
import pe.test.exchange.domain.exception.InvalidExchangeRateException;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.service.ExchangeRateProvider;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

@Component
public class ExchangeRateProviderImpl implements ExchangeRateProvider {

    private final ExchangeRateApiClient apiClient;
    private final String apiKey;

    public ExchangeRateProviderImpl(
        ExchangeRateApiClient apiClient,
        @Value("${exchange-rate.api.key}") String apiKey
    ) {
        this.apiClient = apiClient;
        this.apiKey = apiKey;
    }

    @Override
    public ExchangeRate getExchangeRate(
        CurrencyCode sourceCurrency,
        CurrencyCode targetCurrency
    ) {
        ExchangeRateApiResponse response;

    try {
        response = apiClient.getLatestRates(
        apiKey,
        sourceCurrency.value());
    } catch (FeignException e) {
    throw new ExchangeRateUnavailableException(
        "No se pudo consultar el servicio externo de tipo de cambio", e);
    }
        if (response == null
                || !"success".equals(response.result())
                || response.conversionRates() == null) {
            throw new InvalidExchangeRateException(
                "No se pudo obtener el tipo de cambio"
            );
        }

        BigDecimal rate = response.conversionRates()
                .get(targetCurrency.value());

        if (rate == null) {
            throw new InvalidExchangeRateException(
                "Moneda de destino no disponible"
            );
        }

        return new ExchangeRate(rate);
    }
}
