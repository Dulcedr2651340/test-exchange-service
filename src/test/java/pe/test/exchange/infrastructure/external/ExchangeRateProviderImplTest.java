package pe.test.exchange.infrastructure.external;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import feign.FeignException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Map;

import pe.test.exchange.domain.exception.ExchangeRateUnavailableException;
import pe.test.exchange.domain.exception.InvalidExchangeRateException;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.infrastructure.external.dto.ExchangeRateApiResponse;

class ExchangeRateProviderImplTest {

    private ExchangeRateApiClient apiClient;
    private ExchangeRateProviderImpl provider;

    @BeforeEach
    void setUp() {
        apiClient = mock(ExchangeRateApiClient.class);
        provider = new ExchangeRateProviderImpl(
            apiClient, "test-key"
        );
    }

    @Test
    void shouldReturnValidExchangeRate() {

        ExchangeRateApiResponse response =
            new ExchangeRateApiResponse(
                "success",
                "USD",
                Map.of("PEN", new BigDecimal("3.70"))
            );

        when(apiClient.getLatestRates("test-key", "USD"))
            .thenReturn(response);

        ExchangeRate result = provider.getExchangeRate(
            new CurrencyCode("USD"),
            new CurrencyCode("PEN")
        );

        assertEquals(new BigDecimal("3.70"), result.rate());
    }

    @Test
    void shouldThrowExceptionWhenApiIsUnavailable() {

    FeignException exception = mock(FeignException.class);

    when(exception.status()).thenReturn(503);

    when(apiClient.getLatestRates("test-key", "USD"))
    .thenThrow(exception);

    assertThrows(
        ExchangeRateUnavailableException.class,
        () -> provider.getExchangeRate(
            new CurrencyCode("USD"),
            new CurrencyCode("PEN")
        )
     );
    }

    @Test
    void shouldRejectNullResponse() {

    when(apiClient.getLatestRates("test-key", "USD"))
        .thenReturn(null);

    assertThrows(
        InvalidExchangeRateException.class,
        () -> provider.getExchangeRate(
            new CurrencyCode("USD"),
            new CurrencyCode("PEN")
        )
    );
    }

    @Test
    void shouldRejectMissingTargetCurrency() {

    ExchangeRateApiResponse response =
        new ExchangeRateApiResponse(
            "success",
            "USD",
            Map.of("EUR", new BigDecimal("0.92"))
        );

    when(apiClient.getLatestRates("test-key", "USD"))
        .thenReturn(response);

    assertThrows(
        InvalidExchangeRateException.class,
        () -> provider.getExchangeRate(
            new CurrencyCode("USD"),
            new CurrencyCode("PEN")
        )
    );
}


    @ParameterizedTest
    @ValueSource(strings = {"0", "-3.70"})
    void shouldRejectInvalidExchangeRate(String rate) {

    ExchangeRateApiResponse response =
        new ExchangeRateApiResponse(
            "success",
            "USD",
            Map.of("PEN", new BigDecimal(rate))
        );

    when(apiClient.getLatestRates("test-key", "USD"))
        .thenReturn(response);

    assertThrows(
        InvalidExchangeRateException.class,
        () -> provider.getExchangeRate(
            new CurrencyCode("USD"),
            new CurrencyCode("PEN")
        )
    );
}
}

