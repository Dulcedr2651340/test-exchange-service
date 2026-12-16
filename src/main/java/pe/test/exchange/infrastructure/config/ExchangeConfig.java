package pe.test.exchange.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.test.exchange.domain.service.ExchangeDomainService;

@Configuration
public class ExchangeConfig {
        @Bean
    public ExchangeDomainService exchangeDomainService() {
        return new ExchangeDomainService();
    }
}
