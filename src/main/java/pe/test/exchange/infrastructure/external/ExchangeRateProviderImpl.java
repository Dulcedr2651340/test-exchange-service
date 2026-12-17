
package pe.test.exchange.infrastructure.external;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import pe.test.exchange.domain.exception.RateTimeoutException;
import pe.test.exchange.domain.exception.UnsupportedCurrencyException;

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
                sourceCurrency.value()
            );
        } catch (FeignException e) {
            if (e.status() == 504 || e.getCause() instanceof SocketTimeoutException) {
                throw new RateTimeoutException();
            }
            if (e.status() == 429 || e.status() == 503 || e.status() == 502
                    || e.status() == 500 || e.status() == 408
                    || (e.status() == -1 && !(e instanceof feign.codec.DecodeException))) {
                // Feign incluye la clave en la URL de la excepción original.
                throw new ExchangeRateUnavailableException("Proveedor no disponible", null);
            }
            throw new InvalidExchangeRateException("Error del proveedor");
        }
        if (response == null || !"success".equals(response.result())
                || !sourceCurrency.value().equals(response.baseCode())
                || response.conversionRates() == null || response.conversionRates().isEmpty()) {
            throw new InvalidExchangeRateException("Respuesta inválida del proveedor");
        }
        if (!response.conversionRates().containsKey(targetCurrency.value())) {
            throw new UnsupportedCurrencyException();
        }
        BigDecimal rate = response.conversionRates().get(targetCurrency.value());
        return new ExchangeRate(rate);
    }
}
