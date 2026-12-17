# Exchange Service

Servicio de conversión de monedas. Java 17, Spring Boot 4.0.6, Spring Cloud 2025.1.1,
OpenFeign, Resilience4j 2.3.0, Spring Data JPA, H2, Lombok y Maven Wrapper.

## Ejecución local

Desde la raíz del proyecto usa un JDK 17 o compatible. Define EXCHANGE_RATE_API_KEY
con un gestor de secretos o en el entorno del proceso. En PowerShell 7 puedes
introducirla sin escribir el valor en el historial.

~~~powershell
$env:EXCHANGE_RATE_API_KEY = Read-Host -MaskInput "Clave de ExchangeRate-API"
.\mvnw.cmd spring-boot:run
~~~

En Linux o macOS, con la variable exportada, ejecuta `./mvnw spring-boot:run`.
La clave viaja en la ruta HTTPS del proveedor. Evita registrar URLs completas
también en proxies y trazas. Feign tiene desactivado el registro de peticiones.

## API

~~~bash
curl -i http://localhost:8080/api/conversion -H 'Content-Type: application/json' \
  -d '{"monto":1,"monedaOrigen":"USD","monedaDestino":"PEN"}'
~~~

Ejemplo HTTP 200 con la tasa del servidor de pruebas. La tasa real varía.

~~~json
{"monto":1,"montoConvertido":3.72,"monedaOrigen":"USD","monedaDestino":"PEN","tipoCambio":3.715}
~~~

Para la conversión inversa intercambia las monedas. Se consulta la nueva base.

~~~bash
curl -i http://localhost:8080/api/conversion -H 'Content-Type: application/json' \
  -d '{"monto":-1,"monedaOrigen":"USD","monedaDestino":"PEN"}'
~~~

Respuesta HTTP 400

~~~json
{"codigo":"DATOS_INVALIDOS","mensaje":"El monto debe ser mayor a cero"}
~~~

## Arquitectura y flujo

1. Application recibe el JSON en ExchangeController. Tras la deserialización aplica
   la cuota y adquiere un permiso de concurrencia para todo el caso de uso.
2. ExchangeApplicationService usa ExchangeMapper para crear los objetos de valor.
   Domain valida monto y monedas antes de consultar el puerto ExchangeRateProvider.
3. Infrastructure inyecta el proveedor protegido como implementación primaria.
   OpenFeign consulta latest para la moneda de origen y el adaptador comprueba
   resultado, base y tasa de destino. No se mantiene una transacción SQL durante la llamada.
4. ExchangeDomainService calcula el resultado. Solo entonces se crea Exchange con
   UUID y fecha. ExchangeRepositoryImpl usa ExchangePersistenceMapper y JPA para
   guardar en exchanges. ExchangeMapper construye la respuesta del registro guardado.
5. El permiso se libera también si ocurre un error. Un reintento del proveedor
   nunca repite el guardado. Dos POST independientes sí pueden generar dos filas.

## Precisión monetaria

Money y ExchangeRate exigen valores positivos. DecimalPrecision verifica que
origen, tasa y resultado quepan exactamente en NUMERIC(38,18), con hasta 20
dígitos enteros y 18 fraccionarios significativos. Los ceros finales no afectan
la verificación. No se trunca el origen ni se redondea la tasa.

CurrencyCode normaliza a mayúsculas y usa java.util.Currency para validar
el código ISO 4217 y obtener sus decimales. Se rechazan códigos sin precisión
definida. El producto BigDecimal es exacto. Solo el resultado se redondea con
HALF_EVEN (empates al par). Por ejemplo, para USD, 1.005 produce 1.00 y 1.015
produce 1.02. JPY usa cero decimales y KWD tres. Se rechazan resultados que
redondeen a cero o excedan la capacidad. H2 puede añadir ceros de escala.
La política es provisional para el reto y requiere validación de negocio antes
de producción, incluidas las reglas particulares por producto y mercado.

## Resiliencia

En src/main/resources/application.yaml, Spring Cloud vincula
`spring.cloud.openfeign.client.config.exchangeRateApi`. ProtectionSettings
vincula `exchange-rate.protection` y ProtectionConfig crea los cuatro componentes
independientes. Los valores son iniciales para el reto, pendientes de pruebas de carga.

| Componente | Configuración | Motivo |
|---|---|---|
| Feign | connectTimeout 800 ms, readTimeout 1500 ms | Detectar conexiones fallidas pronto y dar más margen a la lectura. Son límites por intento, no un plazo total. |
| rate | limit-for-period 30, limit-refresh-period 1s, timeout-duration 0ms | Cuota por periodo e instancia. Rechazo inmediato incluso si quedan plazas. |
| bulkhead | max-concurrent-calls 8, max-wait-duration 0ms | Semáforo síncrono sin cola. Acota las solicitudes simultáneas incluso si el proveedor se ralentiza. |
| circuit | failure-rate-threshold 50, sliding-window-size 20, minimum-number-of-calls 10 | Ventana por número de consultas. Evita abrir ante un único fallo aislado. |
| circuit | wait-duration-in-open-state 30s, permitted-number-of-calls-in-half-open-state 3 | Pausa para recuperación y tres consultas de prueba. |
| retry | attempts 3, initial-delay 150ms, multiplier 2 | Un intento inicial y dos reintentos con esperas de 150 y 300 ms. |

El circuito envuelve Retry para contabilizar el resultado de cada consulta lógica.
CLOSED abre al alcanzar el umbral. OPEN evita todo acceso al proveedor. Tras la
espera, la siguiente consulta inicia HALF_OPEN. Según la tasa de fallos de las
sondas se vuelve a CLOSED o a OPEN. Las validaciones locales ocurren antes y el
circuito ignora la moneda de destino ausente en un mapa válido.

Feign usa NEVER_RETRY. Solo se repiten fallos de transporte transitorios y HTTP
408, 429, 500, 502, 503 o 504 del proveedor. No se repiten credenciales rechazadas
ni datos inválidos. El backoff ocupa el permiso de concurrencia. No hay cuota
distribuida ni coordinación entre réplicas. Las solicitudes con JSON ilegible
se rechazan antes del controlador y no consumen cuota.

**Contingencia segura.** Sin otra fuente aprobada ni vigencia autorizada, se
interrumpe la conversión. No se sustituye la tasa ni se registra una operación
sin cotización válida. El cliente recibe un error que distingue la causa.

| HTTP | codigo | Situación |
|---|---|---|
| 400 | JSON_INVALIDO / DATOS_INVALIDOS | JSON ilegible, monto o moneda inválida o destino no disponible |
| 429 | LIMITE_EXCEDIDO | Cuota local agotada |
| 502 | TASA_INVALIDA | Respuesta inválida, base incorrecta, tasa inválida o rechazo permanente del proveedor |
| 503 | SIN_TASA / SATURADO | Circuito abierto, proveedor no disponible tras reintentos o semáforo lleno |
| 504 | TIMEOUT | Tiempo agotado en el último intento |
| 500 | ERROR_INTERNO | Error inesperado sin datos internos |

## Persistencia y pruebas

H2 en memoria usa jdbc:h2:mem:testdb. La consola local está en /h2-console.
Usa las credenciales locales de la configuración. Para revisar las conversiones
ejecuta `SELECT * FROM exchanges ORDER BY created_at DESC`. La información se
pierde al apagar el proceso. La consola y el esquema automático son para desarrollo.
Antes de producción se requieren almacenamiento durable, gestión de secretos,
idempotencia, validación de la política monetaria y calibración según el SLA.

~~~powershell
.\mvnw.cmd validate
.\mvnw.cmd clean test
.\mvnw.cmd clean verify
.\mvnw.cmd dependency:tree
.\mvnw.cmd "-Dtest=ConversionIntegrationTest" test
~~~

Las pruebas usan JUnit, Mockito y MockMvc. ConversionIntegrationTest carga el
contexto real con una base H2 aislada y un HttpServer del JDK en loopback y
puerto dinámico. Así se prueba Feign sin añadir dependencias, claves reales ni
acceso al proveedor. Surefire ejecuta esta clase tanto en test como en verify.
Revisa target/surefire-reports. El test fuerza la transición a HALF_OPEN y
reserva un permiso para simular saturación sin temporizadores de recuperación.
La prueba de timeout utiliza una conexión local sin respuesta.


## Autora

**Dulce Consuelo Rosales Valverde**

Desarrolladora Java Backend.

Proyecto desarrollado como parte del desafío técnico de Reto IBK - NTT DATA.
