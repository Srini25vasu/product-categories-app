# Product Catalog

A self-contained service for managing products and a category tree, with a React UI that shows each
product within its category tree. Product prices can be entered in any supported currency and are
converted to EUR through an open exchange-rate API.

- **Backend** (`backend/`): Kotlin, Spring Boot 4, Spring Data JPA, H2, Flyway, springdoc-openapi
- **Frontend** (`frontend/`): React 19, TypeScript, Vite, TanStack Query, React Router

## Architecture

![Application architecture](docs/images/architecture.jpg)

`docker compose` runs two containers:

- **frontend**: nginx serves the built React app and reverse-proxies `/api`, `/swagger-ui` and
  `/v3/api-docs` to the backend. Browser and API share one origin, so CORS isn't needed. In local
  development the Vite dev server proxies `/api` in the same way.
- **backend**: a Spring Boot service that owns the H2 database. Flyway creates the schema at
  startup. Exchange rates are fetched from an external API only when a non-EUR price is saved, and
  when the currency list is requested. The frontend container waits until the backend's
  `/actuator/health` reports healthy.

## Running it

### With Docker (recommended)

```sh
docker compose up --build
```

| What        | URL                                   |
| ----------- | ------------------------------------- |
| UI          | http://localhost:5173                 |
| Swagger UI  | http://localhost:9080/swagger-ui.html |
| OpenAPI doc | http://localhost:9080/v3/api-docs     |
| H2 console  | http://localhost:9080/h2-console (JDBC URL `jdbc:h2:mem:catalog`, user `sa`) |

The database is in-memory and is seeded with demo categories and products on every start.

### Locally

Requires JDK 21+ and Node 22+.

```sh
cd backend && ./mvnw spring-boot:run      # API on :9080
cd frontend && npm install && npm run dev  # UI on :5173, proxies /api to :9080
```

## Currency exchange

Exchange rates come from an `ExchangeRateProvider`, selected with `EXCHANGE_PROVIDER`:

| Provider                | Value                   | Notes                                                       |
| ----------------------- | ----------------------- | ----------------------------------------------------------- |
| [Frankfurter](https://frankfurter.dev) | `frankfurter` (default) | No API key; ECB reference rates for ~30 currencies          |
| [Fixer](https://fixer.io)              | `fixer`                 | Needs `FIXER_API_KEY`; the free plan is EUR-based, HTTP only |

Frankfurter is the default so the service runs without any sign-up. To use Fixer, copy `.env.example`
to `.env`, set `EXCHANGE_PROVIDER=fixer` and `FIXER_API_KEY`, and restart.

A product stores the price **as entered** (amount + ISO 4217 currency), the **EUR amount**, and the
**rate and rate date** used for the conversion, so every conversion is traceable. The EUR price is
recalculated only when a product's amount or currency changes, not on every edit.

## API overview

| Method | Path                         | Description                                             |
| ------ | ---------------------------- | ------------------------------------------------------- |
| GET    | `/api/categories`            | All categories (flat)                                   |
| GET    | `/api/categories/tree`       | The whole category tree                                 |
| GET    | `/api/categories/{id}`       | One category                                            |
| GET    | `/api/categories/{id}/path`  | Path from the root down to the category                 |
| POST   | `/api/categories`            | Create (`parentId` null → root category)                |
| PUT    | `/api/categories/{id}`       | Rename and/or move to another parent                    |
| DELETE | `/api/categories/{id}`       | Delete an empty category                                |
| GET    | `/api/products`              | List; `?categoryId=` filters (incl. subcategories by default) |
| GET    | `/api/products/{id}`         | One product                                             |
| POST   | `/api/products`              | Create; non-EUR prices are converted                    |
| PUT    | `/api/products/{id}`         | Update                                                  |
| DELETE | `/api/products/{id}`         | Delete                                                  |
| GET    | `/api/currencies`            | Currencies accepted for prices                          |

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details;
validation errors include an `errors` map of field → message.

## Backend design

### High-level design

![Backend high-level design](docs/images/backend-hld.jpg)

The code is packaged by feature (`category`, `product`, `exchange`, `common`). Within each feature it follows the usual three layers:

| Layer | Components | Responsibility |
| ----- | ---------- | -------------- |
| API | `*Controller`, `ApiExceptionHandler`, springdoc | HTTP mapping, Bean Validation of request DTOs, OpenAPI docs, exceptions → RFC 9457 problem details |
| Service | `CategoryService`, `ProductService`, `PriceCalculator` | Business rules and transaction boundaries; entities never leave this layer, only DTOs do |
| Persistence | `CategoryRepository`, `ProductRepository`, Flyway | Spring Data JPA over H2; tree queries as recursive CTEs; schema owned by migrations (`ddl-auto=validate`) |
| Integration | `ExchangeRateProvider` + Frankfurter / Fixer | The only code that talks to an external API. Exactly one implementation is active, picked by `EXCHANGE_PROVIDER` |

Dependencies point one way: controllers → services → repositories / provider. `ProductService`
reaches categories only through `CategoryService`, so category rules (existence, subtree) live in
one place.

### Low-level design

**Classes.** Each controller has one service. Entities (`Category`, `Product` with its embedded
`Price`) are mapped to request/response DTOs by `toResponse()` extension functions.

![Backend class diagram](docs/images/backend-lld-classes.jpg)

**Data model.** `category.parent_id` makes categories a tree (an adjacency list). A product stores
its price as entered, the EUR amount, and the rate and rate date used to convert it. Both foreign keys
are indexed, for the tree walks and for the "category has products" check.

![Entity-relationship diagram](docs/images/backend-lld-er.jpg)

**Creating a product with a foreign-currency price.** The rate is fetched inside the create
transaction. Provider errors become 400 (unknown currency) or 503 (API unavailable) responses
before anything is written.

![Create product sequence](docs/images/backend-lld-create-product.jpg)

**Moving a category.** One recursive query returns the new parent's path to the root. If the
category appears on that path, the move would create a cycle and is rejected with 409.

![Move category sequence](docs/images/backend-lld-move-category.jpg)

**Error mapping**

| Exception | Status |
| --------- | ------ |
| Bean Validation failure (`MethodArgumentNotValidException`) | 400 + `errors` map |
| `UnsupportedCurrencyException` | 400 |
| `NotFoundException` | 404 |
| `ConflictException` (cycle, non-empty delete) | 409 |
| `ExchangeRateUnavailableException` | 503 (logged) |

## Design decisions

- **Category tree as an adjacency list.** Each category has a nullable `parent_id`. The full path
  of a category (`/categories/{id}/path`) and the subtree used to filter products are resolved in a
  single query each with a recursive CTE, so the stated future requirement (full category path) is
  already supported without denormalised data that would need to be kept in sync on moves.
- **Safe deletes.** Deleting a category that still has subcategories or products is rejected
  (409) instead of cascading, so products are never removed as a side effect.
- **No cycles.** Moving a category below itself or one of its descendants is rejected (409).
- **Money.** `BigDecimal` everywhere; EUR amounts are rounded half-even to cents.
- **Schema via Flyway.** `ddl-auto=validate` makes Hibernate verify the entities against the
  migrations. Demo data lives in a separate Flyway location that tests don't load.
- **Swappable rate provider.** External API details are isolated behind `ExchangeRateProvider`;
  failures surface as 503, unknown currencies as 400.

## Tests and checks

```sh
cd backend && ./mvnw verify   # unit + integration tests, ktlint
cd frontend && npm run typecheck && npm run lint && npm run format:check && npx vitest --run && npm run build
```

Backend tests never call the real exchange APIs: provider clients are tested against a mocked HTTP
server, and the API tests replace the provider with a mock.

## Possible next steps

- Pagination and search on the product list
- Caching exchange rates (they change once a day) and the currency list
- A persistent database (e.g. PostgreSQL) — the schema is portable SQL apart from H2 identity syntax
- Generating the frontend API types from the OpenAPI document
