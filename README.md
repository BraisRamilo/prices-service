# Prices Service

Spring Boot service exposing a REST endpoint that returns the price applicable to a product of a brand
(chain) at a given date. When several price lists overlap, the one with the highest `PRIORITY` wins.

## Stack

Java 25 · Spring Boot 3.5 · Spring Data JPA · H2 (in-memory) · Bean Validation · springdoc-openapi · JUnit 5 / Mockito / MockMvc

## Requirements

* JDK 25
* Maven 3.8+

## Run

```bash
mvn spring-boot:run
```

The service starts on `http://localhost:8080`. The H2 database is created and populated on startup
(`schema.sql` + `data.sql`); no extra setup is needed.

* Swagger UI: http://localhost:8080/swagger-ui.html
* H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:pricesdb`, user `sa`, empty password)

## Test

```bash
mvn test
```

* Unit tests: use case (Mockito), controller (`@WebMvcTest`), persistence adapter (`@DataJpaTest`).
* Integration tests: `PriceEndpointIntegrationTest` covers the 5 required scenarios, plus 404 and 400 cases.

## API

`GET /api/v1/brands/{brandId}/products/{productId}/price?applicationDate={ISO-8601 date-time}`

```bash
curl "http://localhost:8080/api/v1/brands/1/products/35455/price?applicationDate=2020-06-14T16:00:00"
```

```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00",
  "endDate": "2020-06-14T18:30:00",
  "price": 25.45,
  "currency": "EUR"
}
```

| Status | Meaning |
|--------|---------|
| 200 | Applicable price found |
| 400 | Missing/malformed `applicationDate`, or non-positive ids |
| 404 | No price applies to the brand/product/date |
| 500 | Unexpected error |

Errors are returned as RFC 7807 `application/problem+json`.

A Postman collection is available in `postman/prices-service.postman_collection.json`
(it includes the 5 required scenarios; `baseUrl` is a collection variable).

## Architecture (hexagonal + DDD)

```
com.example.prices
├── domain
│   ├── model          Price (domain model)
│   ├── exception      PriceNotFoundException
│   └── repository     PriceRepository (output port)
├── application
│   ├── port.in        GetApplicablePriceUseCase (input port)
│   └── service        GetApplicablePriceService (use case implementation)
└── infrastructure
    └── adapter
        ├── in.rest            PriceController, PriceResponse, GlobalExceptionHandler
        └── out.persistence    PriceEntity, PriceJpaRepository, PriceRepositoryAdapter
```

Dependencies point inwards: the domain knows nothing about Spring, JPA or HTTP; the adapters implement/consume the ports.

## Design notes

* Date ranges are inclusive on both ends (`BETWEEN start AND end`).
* The highest-priority price is selected in the database (`ORDER BY priority DESC`, page size 1).
* `PRICES` has a composite index on `(BRAND_ID, PRODUCT_ID, START_DATE, END_DATE)` for the lookup.
* Brand and product ids are path segments (they identify the resource); the date is a query parameter.
* Logs: INFO for requests, WARN for business misses, ERROR for unexpected failures (see `application.properties`).
