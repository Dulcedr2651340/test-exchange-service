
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
                sourceCurrency.value()
            );
        } catch (FeignException e) {
            int status = e.status();

            if (status == -1 || status == 429
                    || status == 503 || status == 504) {

                throw new ExchangeRateUnavailableException(
                    "El servicio de tipo de cambio no está disponible temporalmente",
                    e
                );
            }

            throw new InvalidExchangeRateException(
                "Error al consultar el proveedor de tipo de cambio"
            );
        }

        if (response == null
                || !"success".equals(response.result())
                || response.conversionRates() == null) {

            throw new InvalidExchangeRateException(
                "Respuesta inválida del proveedor de tipo de cambio"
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
