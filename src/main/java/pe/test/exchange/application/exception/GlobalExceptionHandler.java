package pe.test.exchange.application.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import pe.test.exchange.domain.exception.ExchangeRateUnavailableException;
import pe.test.exchange.domain.exception.InvalidAmountException;
import pe.test.exchange.domain.exception.InvalidCurrencyException;
import pe.test.exchange.domain.exception.InvalidExchangeRateException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler({
        InvalidAmountException.class,
        InvalidCurrencyException.class
    })
    public ResponseEntity<Map<String, String>> handleValidation(
            RuntimeException ex) {

        return ResponseEntity.badRequest()
            .body(Map.of("mensaje", ex.getMessage()));
    }

    @ExceptionHandler(InvalidExchangeRateException.class)
    public ResponseEntity<Map<String, String>> handleExchangeRate(
            InvalidExchangeRateException ex) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
            .body(Map.of("mensaje",
                "No se pudo obtener un tipo de cambio válido"));
    }

    @ExceptionHandler(ExchangeRateUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleServiceUnavailable(
        ExchangeRateUnavailableException ex) {

    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(Map.of("mensaje", ex.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
            .body(Map.of("mensaje", "Solicitud JSON inválida"));
    }
}
