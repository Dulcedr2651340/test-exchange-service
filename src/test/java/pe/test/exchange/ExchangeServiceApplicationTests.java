package pe.test.exchange;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
    classes = ExchangeServiceApplication.class,
    properties = "exchange-rate.api.key=test-key"
)
class ExchangeServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}