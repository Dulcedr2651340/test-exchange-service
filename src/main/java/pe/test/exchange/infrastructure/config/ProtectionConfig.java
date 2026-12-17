package pe.test.exchange.infrastructure.config;

import feign.Retryer;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.core.IntervalFunction;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pe.test.exchange.domain.exception.ExchangeRateUnavailableException;
import pe.test.exchange.domain.exception.UnsupportedCurrencyException;
import pe.test.exchange.domain.service.ExchangeRateProvider;
import pe.test.exchange.infrastructure.external.ExchangeRateProviderImpl;

@Configuration
@EnableConfigurationProperties(ProtectionSettings.class)
public class ProtectionConfig {
    @Bean
    Retryer feignRetryer() {
        return Retryer.NEVER_RETRY;
    }

    @Bean
    Retry providerRetry(ProtectionSettings settings) {
        var config = settings.retry();
        return Retry.of("rates", RetryConfig.custom()
                .maxAttempts(config.attempts())
                .intervalFunction(IntervalFunction.ofExponentialBackoff(
                        config.initialDelay().toMillis(), config.multiplier()))
                .retryExceptions(ExchangeRateUnavailableException.class)
                .build());
    }

    @Bean
    CircuitBreaker providerCircuit(ProtectionSettings settings) {
        var config = settings.circuit();
        return CircuitBreaker.of("rates", CircuitBreakerConfig.custom()
                .failureRateThreshold(config.failureRateThreshold())
                .slidingWindowSize(config.slidingWindowSize())
                .minimumNumberOfCalls(config.minimumNumberOfCalls())
                .waitDurationInOpenState(config.waitDurationInOpenState())
                .permittedNumberOfCallsInHalfOpenState(config.permittedNumberOfCallsInHalfOpenState())
                .ignoreExceptions(UnsupportedCurrencyException.class)
                .build());
    }

    @Bean
    Bulkhead conversionBulkhead(ProtectionSettings settings) {
        var config = settings.bulkhead();
        return Bulkhead.of("conversion", BulkheadConfig.custom()
                .maxConcurrentCalls(config.maxConcurrentCalls())
                .maxWaitDuration(config.maxWaitDuration()).build());
    }

    @Bean
    RateLimiter conversionRateLimit(ProtectionSettings settings) {
        var config = settings.rate();
        return RateLimiter.of("conversion", RateLimiterConfig.custom()
                .limitForPeriod(config.limitForPeriod())
                .limitRefreshPeriod(config.limitRefreshPeriod())
                .timeoutDuration(config.timeoutDuration()).build());
    }

    @Bean
    @Primary
    ExchangeRateProvider protectedProvider(ExchangeRateProviderImpl provider, Retry retry, CircuitBreaker circuit) {
        // El circuito mide una consulta lógica, incluidos sus reintentos.
        return (source, target) -> circuit.executeSupplier(() ->
                retry.executeSupplier(() -> provider.getExchangeRate(source, target)));
    }
}
