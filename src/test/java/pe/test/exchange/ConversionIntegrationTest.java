package pe.test.exchange;

import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import pe.test.exchange.infrastructure.persistence.ExchangeJpaRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "exchange-rate.api.key=test-only",
        "spring.datasource.url=jdbc:h2:mem:flow",
        "spring.cloud.openfeign.client.config.exchangeRateApi.readTimeout=400",
        "exchange-rate.protection.retry.initial-delay=1ms",
        "exchange-rate.protection.circuit.minimum-number-of-calls=2",
        "exchange-rate.protection.circuit.permitted-number-of-calls-in-half-open-state=1",
        "exchange-rate.protection.bulkhead.max-concurrent-calls=1",
        "exchange-rate.protection.rate.limit-for-period=1000"
})
class ConversionIntegrationTest {
    private static final String REQUEST = """
            {"monto":1,"monedaOrigen":"USD","monedaDestino":"PEN"}
            """;
    private static final String VALID = """
            {"result":"success","base_code":"USD","conversion_rates":{"PEN":3.715}}
            """;
    private static HttpServer server;
    private static final AtomicInteger calls = new AtomicInteger();
    private static volatile int statusCode;
    private static volatile int failures;
    private static volatile String body;

    @Autowired WebApplicationContext context;
    @Autowired ExchangeJpaRepository repository;
    @Autowired CircuitBreaker circuit;
    @Autowired Bulkhead bulkhead;
    private MockMvc mvc;

    @DynamicPropertySource
    static void provider(DynamicPropertyRegistry properties) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/test-only/latest/USD", http -> {
            int attempt = calls.incrementAndGet();
            int code = attempt <= failures ? statusCode : 200;
            if (code == 0) {
                // Sin cabeceras ni cuerpo hasta que el cliente agote el tiempo de lectura.
                return;
            }
            try (http) {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                http.getResponseHeaders().set("Content-Type", "application/json");
                http.sendResponseHeaders(code, bytes.length);
                http.getResponseBody().write(bytes);
            }
        });
        server.start();
        properties.add("exchange-rate.api.base-url", () -> "http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterAll
    static void stop() {
        if (server != null) server.stop(0);
    }

    @BeforeEach
    void reset() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
        circuit.reset();
        calls.set(0);
        statusCode = 503;
        failures = 0;
        body = VALID;
    }

    private ResultActions convert(String json) throws Exception {
        return mvc.perform(post("/api/conversion").contentType("application/json").content(json));
    }

    private void rejected(String json, int status, String code) throws Exception {
        convert(json).andExpect(status().is(status))
                .andExpect(jsonPath("$.codigo").value(code))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(result -> assertFalse(result.getResponse().getContentAsString().contains("test-only")));
        assertEquals(0, repository.count());
    }

    @Test
    void retriesThenPersistsExactlyOnce() throws Exception {
        failures = 1;
        convert(REQUEST).andExpect(status().isOk())
                .andExpect(jsonPath("$.monto").value(1))
                .andExpect(jsonPath("$.montoConvertido").value(3.72))
                .andExpect(jsonPath("$.tipoCambio").value(3.715))
                .andExpect(jsonPath("$.monedaOrigen").value("USD"))
                .andExpect(jsonPath("$.monedaDestino").value("PEN"));
        assertEquals(2, calls.get());
        assertEquals(1, repository.count());
        var row = repository.findAll().get(0);
        assertEquals(0, new BigDecimal("3.72").compareTo(row.getTargetAmount()));
        assertEquals(0, new BigDecimal("3.715").compareTo(row.getExchangeRate()));
        assertEquals(0, BigDecimal.ONE.compareTo(row.getSourceAmount()));
        assertEquals("USD", row.getSourceCurrency());
        assertEquals("PEN", row.getTargetCurrency());
    }

    @Test
    void rejectsBadInputBeforeCallingProvider() throws Exception {
        rejected("{", 400, "JSON_INVALIDO");
        rejected(REQUEST.replace("1", "-1"), 400, "DATOS_INVALIDOS");
        rejected(REQUEST.replace("USD", "XY"), 400, "DATOS_INVALIDOS");
        rejected(REQUEST.replace("1", "1e20"), 400, "DATOS_INVALIDOS");
        rejected(REQUEST.replace("1", "1e-19"), 400, "DATOS_INVALIDOS");
        assertEquals(0, calls.get());
    }

    @Test
    void unsupportedCurrencyDoesNotAffectCircuit() throws Exception {
        body = VALID.replace("PEN", "EUR");
        rejected(REQUEST, 400, "DATOS_INVALIDOS");
        assertEquals(0, circuit.getMetrics().getNumberOfBufferedCalls());
        assertEquals(1, calls.get());
    }

    @Test
    void rejectsMismatchedBase() throws Exception {
        body = VALID.replace("USD", "EUR");
        rejected(REQUEST, 502, "TASA_INVALIDA");
        assertEquals(1, calls.get());
    }

    @ParameterizedTest
    @CsvSource({"401,502,TASA_INVALIDA,1", "503,503,SIN_TASA,3", "0,504,TIMEOUT,3"})
    void respectsAttemptBudget(int upstream, int expected, String code, int attempts) throws Exception {
        statusCode = upstream;
        failures = 10;
        rejected(REQUEST, expected, code);
        assertEquals(attempts, calls.get());
    }

    @Test
    void openCircuitBlocksCallsAndSuccessfulProbeClosesIt() throws Exception {
        failures = 6;
        rejected(REQUEST, 503, "SIN_TASA");
        rejected(REQUEST, 503, "SIN_TASA");
        assertEquals(CircuitBreaker.State.OPEN, circuit.getState());
        rejected(REQUEST, 503, "SIN_TASA");
        assertEquals(6, calls.get());
        circuit.transitionToHalfOpenState();
        convert(REQUEST).andExpect(status().isOk());
        assertEquals(CircuitBreaker.State.CLOSED, circuit.getState());
        assertEquals(7, calls.get());
    }

    @Test
    void rejectsWhileOnlyPermitIsOccupied() throws Exception {
        bulkhead.acquirePermission();
        try {
            rejected(REQUEST, 503, "SATURADO");
            assertEquals(0, calls.get());
        } finally {
            bulkhead.onComplete();
        }
    }
}
