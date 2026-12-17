package pe.test.exchange;

import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pe.test.exchange.application.controller.ExchangeController;
import pe.test.exchange.application.exception.GlobalExceptionHandler;
import pe.test.exchange.application.service.ExchangeApplicationService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ControllerLimitTest {
    @Test
    void quotaRejectsSecondRequestEvenAfterUnexpectedError() throws Exception {
        var service = mock(ExchangeApplicationService.class);
        when(service.convert(any())).thenThrow(new IllegalStateException("sensitive"));
        var limiter = RateLimiter.of("test", RateLimiterConfig.custom().limitForPeriod(1)
                .limitRefreshPeriod(Duration.ofHours(1)).timeoutDuration(Duration.ZERO).build());
        var controller = new ExchangeController(service, Bulkhead.ofDefaults("test"), limiter);
        var mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        var request = post("/api/conversion").contentType("application/json").content("{}");
        mvc.perform(request).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.mensaje").value("Error interno"));
        mvc.perform(request).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.codigo").value("LIMITE_EXCEDIDO"));
        verify(service).convert(any());
    }
}
