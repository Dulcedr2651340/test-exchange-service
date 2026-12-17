package pe.test.exchange.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import pe.test.exchange.application.dto.ExchangeRequest;
import pe.test.exchange.application.dto.ExchangeResponse;
import pe.test.exchange.application.mapper.ExchangeMapper;
import pe.test.exchange.application.service.ExchangeApplicationService;
import pe.test.exchange.domain.model.Exchange;
import pe.test.exchange.domain.model.valueobject.CurrencyCode;
import pe.test.exchange.domain.model.valueobject.ExchangeRate;
import pe.test.exchange.domain.repository.ExchangeRepository;
import pe.test.exchange.domain.service.ExchangeDomainService;
import pe.test.exchange.domain.service.ExchangeRateProvider;

public class ExchangeApplicationServiceTest {
     @Test
    void shouldConvertAndSaveExchange() {

        ExchangeRepository repository =
                mock(ExchangeRepository.class);

        ExchangeRateProvider provider =
                mock(ExchangeRateProvider.class);

        ExchangeApplicationService service =
                new ExchangeApplicationService(
                        repository,
                        provider,
                        new ExchangeDomainService(),
                        new ExchangeMapper()
                );

        ExchangeRequest request = new ExchangeRequest(
                new BigDecimal("100"),
                "USD",
                "PEN"
        );

        when(provider.getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        )).thenReturn(
                new ExchangeRate(new BigDecimal("3.70"))
        );

        when(repository.save(any(Exchange.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExchangeResponse response = service.convert(request);

        assertEquals(
                0,
                new BigDecimal("370")
                        .compareTo(response.montoConvertido())
        );

        assertEquals("USD", response.monedaOrigen());
        assertEquals("PEN", response.monedaDestino());

        verify(provider, times(1)).getExchangeRate(
                new CurrencyCode("USD"),
                new CurrencyCode("PEN")
        );

        verify(repository, times(1))
                .save(any(Exchange.class));
    }

    @Test
    void providerFailureNeverReachesRepository() {
        var repository = mock(ExchangeRepository.class);
        var provider = mock(ExchangeRateProvider.class);
        var service = new ExchangeApplicationService(repository, provider,
                new ExchangeDomainService(), new ExchangeMapper());
        var failure = new pe.test.exchange.domain.exception.ExchangeRateUnavailableException("test", null);
        when(provider.getExchangeRate(any(), any())).thenThrow(failure);
        org.junit.jupiter.api.Assertions.assertThrows(failure.getClass(),
                () -> service.convert(new ExchangeRequest(BigDecimal.ONE, "USD", "PEN")));
        org.mockito.Mockito.verifyNoInteractions(repository);
    }
}
