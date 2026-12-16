# Desafío Técnico – API de Tipo de Cambio

## Descripción

Microservicio REST desarrollado en Java y Spring Boot que permite realizar conversiones entre distintas monedas, utilizando tipos de cambio obtenidos de un servicio externo mediante OpenFeign.

Cada conversión exitosa se almacena en una base de datos H2.

La solución aplica principios de Domain-Driven Design (DDD), separación de responsabilidades, inversión de dependencias, manejo centralizado de excepciones y pruebas automatizadas.

## Stack tecnológico

| Tecnología | Versión |
|---|---|
| Java | 17 (probado con JDK 21) |
| Spring Boot | 4.0.6 |
| Spring Cloud OpenFeign | 2025.1.1 |
| Spring Data JPA | Incluido |
| Hibernate | Incluido |
| H2 | Base de datos en memoria |
| Lombok | Incluido |
| JUnit 5 | Pruebas automatizadas |
| Mockito | Simulación de dependencias |
| Maven | Maven Wrapper |
| Bruno | Pruebas funcionales de la API |

## Arquitectura

El proyecto está organizado en tres capas siguiendo principios de Domain-Driven Design (DDD).

### Domain

Contiene las reglas de negocio y los modelos del dominio, independientes de los detalles de infraestructura.

- Entidades de dominio.
- Value Objects inmutables mediante records.
- Servicios de dominio.
- Interfaces de repositorio.
- Contrato del proveedor de tipo de cambio.
- Excepciones de dominio.

### Application

Orquesta los casos de uso y expone las operaciones mediante una API REST.

- Controllers.
- Application Services.
- DTOs de entrada y salida.
- Mappers.
- Manejo centralizado de excepciones.

### Infrastructure

Contiene las implementaciones técnicas necesarias para la comunicación con servicios externos y la persistencia.

- Cliente HTTP OpenFeign.
- Implementación del proveedor de tipo de cambio.
- Entidades JPA.
- Repositorios Spring Data JPA.
- Mappers de persistencia.
- Configuración de Spring.

## Estructura del proyecto

```text
pe.test.exchange
├── domain
│   ├── model
│   │   └── valueobject
│   ├── repository
│   ├── service
│   └── exception
├── application
│   ├── controller
│   ├── dto
│   ├── exception
│   ├── mapper
│   └── service
└── infrastructure
    ├── config
    ├── external
    │   └── dto
    └── persistence
```

## Flujo de la aplicación

1. ExchangeController recibe la solicitud HTTP.
2. ExchangeApplicationService orquesta el caso de uso.
3. ExchangeMapper transforma los datos de entrada en objetos de dominio.
4. Los Value Objects validan el monto y los códigos de moneda.
5. ExchangeRateProvider obtiene el tipo de cambio mediante su implementación en infraestructura.
6. ExchangeDomainService realiza el cálculo de conversión.
7. Se crea la entidad de dominio Exchange.
8. ExchangeRepository almacena la operación mediante su implementación JPA.
9. ExchangeMapper transforma el resultado en un DTO de respuesta.
10. ExchangeController devuelve la respuesta HTTP.

## Requisitos previos

- JDK 17 o superior.
- Git.
- Conexión a Internet.
- API Key válida de ExchangeRate-API.

El proyecto fue compilado con Java 17 y probado utilizando JDK 21.

No es necesario instalar Maven, ya que el proyecto incluye Maven Wrapper.

## Configuración

### Clonar el repositorio

```bash
git clone https://github.com/Dulcedr2651340/test-exchange-service.git
cd test-exchange-service
```

### Configurar la API Key

La API Key se configura mediante una variable de entorno para evitar exponer credenciales en el código fuente.

#### Windows - CMD

```cmd
set EXCHANGE_RATE_API_KEY=TU_API_KEY
```

#### Windows - PowerShell

```powershell
$env:EXCHANGE_RATE_API_KEY="TU_API_KEY"
```

#### Linux / macOS

```bash
export EXCHANGE_RATE_API_KEY="TU_API_KEY"
```

La configuración se encuentra en `application.yaml`:

```yaml
exchange-rate:
  api:
    base-url: https://v6.exchangerate-api.com/v6
    key: ${EXCHANGE_RATE_API_KEY}
```

## Ejecución del proyecto

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en:

http://localhost:8080

## API REST

### Conversión de moneda

- **Método:** POST
- **Endpoint:** `/api/conversion`
- **Content-Type:** application/json

### Request

```json
{
  "monto": 100,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN"
}
```

### Response - 200 OK

```json
{
  "monto": 100,
  "montoConvertido": 347.9000,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN",
  "tipoCambio": 3.4790
}
```

El tipo de cambio y el monto convertido pueden variar según la información proporcionada por el servicio externo.

### Conversión inversa

Request:

```json
{
  "monto": 100,
  "monedaOrigen": "PEN",
  "monedaDestino": "USD"
}
```

Response - 200 OK:

```json
{
  "monto": 100,
  "montoConvertido": 28.7400,
  "monedaOrigen": "PEN",
  "monedaDestino": "USD",
  "tipoCambio": 0.2874
}
```

## Integración externa

Se utiliza [ExchangeRate-API](https://www.exchangerate-api.com/) como proveedor de tipos de cambio.

```http
GET /{apiKey}/latest/{baseCurrency}
```

La comunicación se realiza mediante Spring Cloud OpenFeign.

El dominio define el contrato `ExchangeRateProvider`, cuya implementación se encuentra en infraestructura mediante `ExchangeRateProviderImpl`.

Esto permite desacoplar las reglas de negocio del proveedor externo y facilita la sustitución de su implementación.

### Configuración de tiempos de espera

Se establecieron tiempos de espera para evitar esperas prolongadas durante la comunicación con el servicio externo.

| Configuración | Valor |
|---|---|
| connectTimeout | 3000 ms |
| readTimeout | 5000 ms |

Configuración en `application.yaml`:

```yaml
spring:
  cloud:
    openfeign:
      client:
        config:
          exchangeRateApi:
            connectTimeout: 3000
            readTimeout: 5000
```

Las excepciones de Feign se encapsulan mediante `ExchangeRateUnavailableException`, evitando que la capa de aplicación dependa directamente de las excepciones del cliente HTTP.

## Reglas de negocio

- El monto debe ser mayor a cero.
- El monto no puede ser nulo.
- Los códigos de moneda son obligatorios.
- Los códigos de moneda deben contener exactamente tres letras.
- Los códigos de moneda deben ser reconocidos por `java.util.Currency`.
- Los códigos de moneda se normalizan a mayúsculas.
- El tipo de cambio debe ser mayor a cero.
- Los cálculos monetarios utilizan `BigDecimal` para mantener la precisión decimal.
- Cada conversión exitosa se almacena en la base de datos.
- Las solicitudes inválidas no generan registros de conversión.

## Manejo de excepciones

El manejo de errores se centraliza mediante `GlobalExceptionHandler`, utilizando la anotación `@RestControllerAdvice`.

### Códigos de respuesta HTTP

| Código HTTP | Descripción |
|---|---|
| 200 OK | Conversión realizada correctamente. |
| 400 Bad Request | Monto inválido, moneda inválida o solicitud JSON incorrecta. |
| 502 Bad Gateway | No se obtuvo un tipo de cambio válido del proveedor externo. |
| 503 Service Unavailable | No se pudo consultar el servicio externo de tipo de cambio. |

### Excepciones personalizadas

| Excepción | Responsabilidad |
|---|---|
| InvalidAmountException | Validar montos nulos, negativos o iguales a cero. |
| InvalidCurrencyException | Validar códigos de moneda. |
| InvalidExchangeRateException | Gestionar tipos de cambio inválidos o respuestas no válidas del proveedor. |
| ExchangeRateUnavailableException | Gestionar fallos de comunicación con el servicio externo. |

### Ejemplo: monto inválido

Request:

```json
{
  "monto": -100,
  "monedaOrigen": "USD",
  "monedaDestino": "PEN"
}
```

Response - 400 Bad Request:

```json
{
  "mensaje": "El monto debe ser mayor a cero"
}
```

### Ejemplo: formato de moneda inválido

Request:

```json
{
  "monto": 100,
  "monedaOrigen": "US",
  "monedaDestino": "PEN"
}
```

Response - 400 Bad Request:

```json
{
  "mensaje": "El código de moneda debe contener exactamente tres letras"
}
```

### Ejemplo: moneda no reconocida

Request:

```json
{
  "monto": 100,
  "monedaOrigen": "USD",
  "monedaDestino": "XYZ"
}
```

Response - 400 Bad Request:

```json
{
  "mensaje": "Código de moneda inválido: XYZ"
}
```

## Persistencia

Se utiliza H2 como base de datos en memoria y Spring Data JPA para almacenar las conversiones realizadas.

La entidad de dominio `Exchange` se mantiene separada de la entidad JPA `ExchangeEntity`.

La transformación entre ambas se realiza mediante `ExchangePersistenceMapper`.

### Tabla exchanges

| Campo | Descripción |
|---|---|
| id | Identificador UUID |
| source_amount | Monto original |
| source_currency | Moneda de origen |
| target_currency | Moneda de destino |
| exchange_rate | Tipo de cambio aplicado |
| target_amount | Monto convertido |
| created_at | Fecha y hora de la operación |

### Consola H2

http://localhost:8080/h2-console

| Parámetro | Valor |
|---|---|
| JDBC URL | jdbc:h2:mem:testdb |
| Usuario | sa |
| Password | password |

Consulta para visualizar las conversiones:

```sql
SELECT * FROM EXCHANGES
ORDER BY CREATED_AT DESC;
```

Al tratarse de una base de datos en memoria, los registros no se conservan después de detener la aplicación.

La consola H2 y sus credenciales están destinadas al entorno local de desarrollo.

## Pruebas automatizadas

Se implementaron pruebas utilizando JUnit 5 y Mockito para validar las reglas de negocio, la orquestación del caso de uso y el comportamiento de la integración externa.

| Clase | Responsabilidad |
|---|---|
| MoneyTest | Validación de montos. |
| CurrencyCodeTest | Validación y normalización de códigos de moneda. |
| ExchangeRateTest | Validación del tipo de cambio. |
| ExchangeDomainServiceTest | Lógica de conversión. |
| ExchangeApplicationServiceTest | Orquestación y persistencia simulada. |
| ExchangeRateProviderImplTest | Comportamiento del proveedor externo mediante Mockito. |
| ExchangeServiceApplicationTests | Carga del contexto de Spring Boot. |

### Pruebas del proveedor externo

La clase `ExchangeRateProviderImplTest` verifica los siguientes escenarios:

- Obtención exitosa del tipo de cambio.
- Fallo de comunicación con la API externa.
- Respuesta nula del proveedor.
- Moneda de destino no disponible.
- Tipo de cambio igual a cero.
- Tipo de cambio negativo.

Se utilizan pruebas parametrizadas para validar diferentes valores inválidos del tipo de cambio.

### Ejecutar todas las pruebas

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux / macOS:

```bash
./mvnw clean verify
```

### Resultado de la validación

```text
Tests run: 25
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Las pruebas unitarias utilizan dependencias simuladas cuando corresponde y no requieren consumir la API externa.

## Pruebas manuales

Se realizaron pruebas funcionales utilizando Bruno para verificar el comportamiento del endpoint REST.

| Escenario | HTTP esperado | Resultado |
|---|---|---|
| Conversión USD a PEN | 200 OK | Aprobado |
| Monto negativo | 400 Bad Request | Aprobado |
| Monto cero | 400 Bad Request | Aprobado |
| Moneda inválida (XYZ) | 400 Bad Request | Aprobado |
| Monto nulo | 400 Bad Request | Aprobado |
| Conversión PEN a USD | 200 OK | Aprobado |

**Resultado: 6 de 6 escenarios aprobados.**

### Validación de persistencia

Se verificaron los registros almacenados mediante la consola H2.

| Monto original | Moneda origen | Tipo de cambio | Monto convertido | Moneda destino |
|---|---|---|---|---|
| 100 | USD | 3.4790 | 347.90 | PEN |
| 400 | USD | 3.4790 | 1391.60 | PEN |
| 80 | USD | 3.4790 | 278.32 | PEN |
| 100 | PEN | 0.2874 | 28.74 | USD |

Se comprobó que las solicitudes inválidas no generaron registros en la base de datos.

Los fallos del proveedor externo fueron evaluados mediante pruebas unitarias con Mockito.

## Consideraciones de diseño

- Domain-Driven Design (DDD).
- Principios SOLID.
- Inversión de dependencias.
- Inyección de dependencias por constructor.
- Separación de responsabilidades.
- Value Objects inmutables mediante records.
- Uso de BigDecimal para cálculos monetarios.
- Separación entre entidades de dominio y entidades JPA.
- Desacoplamiento del proveedor externo mediante interfaces.
- Manejo centralizado de excepciones.
- Configuración de tiempos de espera para servicios externos.
- Protección de credenciales mediante variables de entorno.
- Pruebas unitarias con JUnit 5 y Mockito.

## Autora

**Dulce Consuelo Rosales Valverde**

Desarrolladora Java Backend.

Proyecto desarrollado como parte del desafío técnico de Reto IBK - NTT DATA.
