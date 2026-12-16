package pe.test.exchange.application.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pe.test.exchange.application.dto.ExchangeRequest;
import pe.test.exchange.application.dto.ExchangeResponse;
import pe.test.exchange.application.service.ExchangeApplicationService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExchangeController {
    
    private final ExchangeApplicationService exchangeService;

    @PostMapping("/conversion")
    public ResponseEntity<ExchangeResponse> convert(
            @RequestBody ExchangeRequest request) {

        return ResponseEntity.ok(exchangeService.convert(request));
    }
}
