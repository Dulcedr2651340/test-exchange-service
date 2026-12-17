package pe.test.exchange.application.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.ratelimiter.RateLimiter;
import pe.test.exchange.application.dto.ExchangeRequest;
import pe.test.exchange.application.dto.ExchangeResponse;
import pe.test.exchange.application.service.ExchangeApplicationService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExchangeController {
    
    private final ExchangeApplicationService exchangeService;
    private final Bulkhead bulkhead;
    private final RateLimiter rateLimiter;

    @PostMapping("/conversion")
    public ResponseEntity<ExchangeResponse> convert(
            @RequestBody ExchangeRequest request) {

        return ResponseEntity.ok(rateLimiter.executeSupplier(() ->
                bulkhead.executeSupplier(() -> exchangeService.convert(request))));
    }
}
