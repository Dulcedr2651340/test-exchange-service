package pe.test.exchange.infrastructure.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("exchange-rate.protection")
public record ProtectionSettings(Retries retry, Circuit circuit, Capacity bulkhead, Traffic rate) {
    public record Capacity(int maxConcurrentCalls, Duration maxWaitDuration) {}
    public record Traffic(int limitForPeriod, Duration limitRefreshPeriod, Duration timeoutDuration) {}
    public record Retries(int attempts, Duration initialDelay, double multiplier) {}
    public record Circuit(float failureRateThreshold, int slidingWindowSize,
                          int minimumNumberOfCalls, Duration waitDurationInOpenState,
                          int permittedNumberOfCallsInHalfOpenState) {}
}
