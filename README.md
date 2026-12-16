# Desafío Técnico – API de Tipo de Cambio

## Descripción

Microservicio REST desarrollado en Java y Spring Boot que permite
realizar conversiones entre distintas monedas, utilizando tipos
de cambio obtenidos de un servicio externo mediante OpenFeign.

Cada conversión exitosa se almacena en una base de datos H2.

La solución aplica Domain-Driven Design (DDD), separación de
responsabilidades, manejo centralizado de excepciones y pruebas
automatizadas.

## Stack tecnológico

| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.6 |
| Spring Cloud OpenFeign | 2025.1.1 |
| Spring Data JPA | Incluido |
| Hibernate | Incluido |
| H2 | Base de datos en memoria |
| Lombok | Incluido |
| JUnit 5 | Pruebas automatizadas |
| Mockito | Simulación de dependencias |
| Maven | Maven Wrapper |

## Arquitectura

El proyecto está organizado en tres capas siguiendo los
principios de Domain-Driven Design (DDD).

### Domain

Contiene las reglas de negocio y los modelos del dominio,
independientes de los detalles de infraestructura.

- Entidades de dominio.
- Value Objects inmutables mediante records.
- Servicios de dominio.
- Interfaces de repositorio.
- Excepciones de negocio.

### Application

Orquesta los casos de uso y expone las operaciones mediante
una API REST.

- Controllers.
- Application Services.
- DTOs de entrada y salida.
- Mappers.
- Manejo centralizado de excepciones.

### Infrastructure

Contiene las implementaciones técnicas necesarias para
la comunicación con servicios externos y la persistencia.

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

## Requisitos previos

- JDK 17 o superior compatible con el proyecto.
- Git.
- Conexión a Internet.
- API Key válida de ExchangeRate-API.

No es necesario instalar Maven, ya que el proyecto incluye
Maven Wrapper.

## Configuración

Clonar el repositorio:

```bash
git clone https://github.com/Dulcedr2651340/test-exchange-service.git
cd test-exchange-service
```

La API Key se configura mediante una variable de entorno
para evitar exponer credenciales en el código fuente.

### Windows - CMD

```cmd
set EXCHANGE_RATE_API_KEY=TU_API_KEY
```

### Windows - PowerShell

```powershell
$env:EXCHANGE_RATE_API_KEY="TU_API_KEY"
```

### Linux / macOS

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

```cmd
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

**Método:** POST

**Endpoint:** `/api/conversion`

**Content-Type:** `application/json`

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

El tipo de cambio y el monto convertido pueden variar
según la información proporcionada por el servicio externo.

## Integración externa

Se utiliza ExchangeRate-API como proveedor de tipos de cambio.

```text
GET /{apiKey}/latest/{baseCurrency}
```

La comunicación se realiza mediante Spring Cloud OpenFeign.

El dominio define el contrato `ExchangeRateProvider`,
cuya implementación se encuentra en infraestructura.

Esto permite desacoplar las reglas de negocio del proveedor
externo.

## Reglas de negocio

- El monto debe ser mayor a cero.
- El monto no puede ser nulo.
- Los códigos de moneda deben contener exactamente tres letras.
- Los códigos de moneda se normalizan a mayúsculas.
- El tipo de cambio debe ser mayor a cero.
- Los cálculos monetarios utilizan BigDecimal.
- Cada conversión exitosa se almacena en la base de datos.

## Manejo de excepciones

El manejo de errores se centraliza mediante
`GlobalExceptionHandler`.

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

### Ejemplo: código de moneda inválido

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

## Persistencia

Se utiliza H2 como base de datos en memoria y Spring Data JPA
para almacenar las conversiones realizadas.

La tabla `exchanges` contiene:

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
SELECT * FROM EXCHANGES;
```

Al tratarse de una base de datos en memoria, los registros
no se conservan después de detener la aplicación.

## Pruebas automatizadas

Se implementaron pruebas utilizando JUnit 5 y Mockito.

| Clase | Responsabilidad |
|---|---|
| MoneyTest | Validación de montos |
| CurrencyCodeTest | Validación de códigos de moneda |
| ExchangeRateTest | Validación del tipo de cambio |
| ExchangeDomainServiceTest | Lógica de conversión |
| ExchangeApplicationServiceTest | Orquestación y persistencia simulada |
| ExchangeServiceApplicationTests | Carga del contexto de Spring Boot |

### Ejecutar todas las pruebas

Windows:

```cmd
.\mvnw.cmd clean verify
```

Linux / macOS:

```bash
./mvnw clean verify
```

### Resultado de la validación

```text
Tests run: 18
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

Las pruebas unitarias no requieren consumir la API externa.

## Consideraciones de diseño

- Domain-Driven Design (DDD).
- Principios SOLID.
- Inversión de dependencias.
- Inyección de dependencias por constructor.
- Value Objects inmutables.
- Separación entre entidades de dominio y entidades JPA.
- Manejo centralizado de excepciones.
- Protección de credenciales mediante variables de entorno.

## Autora

Dulce Consuelo Rosales Valverde

Desarrolladora Java Backend

Proyecto desarrollado como parte del desafío técnico
de NTT DATA.
