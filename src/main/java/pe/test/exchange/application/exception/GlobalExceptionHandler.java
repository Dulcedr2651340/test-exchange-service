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

import pe.test.exchange.domain.exception.RateTimeoutException;
import pe.test.exchange.domain.exception.UnsupportedCurrencyException;
import org.springframework.web.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private ResponseEntity<Map<String, String>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of("codigo", code, "mensaje", message));
    }

    @ExceptionHandler({InvalidAmountException.class, InvalidCurrencyException.class,
            UnsupportedCurrencyException.class})
    public ResponseEntity<?> validation(RuntimeException ex) {
        return error(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> json() {
        return error(HttpStatus.BAD_REQUEST, "JSON_INVALIDO", "Solicitud JSON inválida");
    }

    @ExceptionHandler(InvalidExchangeRateException.class)
    public ResponseEntity<?> invalidRate() {
        return error(HttpStatus.BAD_GATEWAY, "TASA_INVALIDA", "Respuesta inválida del proveedor");
    }

    @ExceptionHandler(RateTimeoutException.class)
    public ResponseEntity<?> timeout() {
        return error(HttpStatus.GATEWAY_TIMEOUT, "TIMEOUT", "Tiempo de espera agotado");
    }

    @ExceptionHandler({ExchangeRateUnavailableException.class,
            io.github.resilience4j.circuitbreaker.CallNotPermittedException.class})
    public ResponseEntity<?> unavailable() {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "SIN_TASA", "Proveedor no disponible");
    }

    @ExceptionHandler(io.github.resilience4j.ratelimiter.RequestNotPermitted.class)
    public ResponseEntity<?> limited() {
        return error(HttpStatus.TOO_MANY_REQUESTS, "LIMITE_EXCEDIDO", "Demasiadas solicitudes");
    }

    @ExceptionHandler(io.github.resilience4j.bulkhead.BulkheadFullException.class)
    public ResponseEntity<?> busy() {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "SATURADO", "Capacidad temporalmente agotada");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> unexpected(Exception ex) {
        if (ex instanceof ErrorResponse webError) {
            return ResponseEntity.status(webError.getStatusCode())
                    .headers(webError.getHeaders())
                    .body(Map.of("codigo", "HTTP_ERROR", "mensaje", "Solicitud no procesada"));
        }
        org.slf4j.LoggerFactory.getLogger(getClass()).error("Error de conversión {}", ex.getClass().getName());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO", "Error interno");
    }
}
