# TP – Event Sourcing & CQRS (Spring Boot, Axon Framework, Axon Server)

Java 21 · Spring Boot 3.3 · Axon 4.10 · PostgreSQL · Axon Server

## Run
```
docker compose up -d        # PostgreSQL 5432, PgAdmin 8088, Axon Server 8024/8124
mvn spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui.html · Axon Server: http://localhost:8024

Step 1-6 only (no Axon Server): uncomment the `axon-server-connector` exclusion in `pom.xml`
(the Event Store then lives in PostgreSQL through JPA). Step 7: exclusion removed (current state).

## Endpoints
Command side (`/commands/accounts`): `POST /add`, `/credit`, `/debit`, `/updateStatus`
Query side (`/queries/accounts`): `GET /all`, `/statement/{id}`, `/watch/{id}` (SSE)

## Mapping to the TP steps
| Step | Where |
|---|---|
| 1 deps, exclusion | `pom.xml` |
| 2 command side | `commands/{controllers,commands,dto,aggregates}` |
| 3 events + Jackson | `events/`, `axon.serializer.*` in `application.properties` |
| 4 PostgreSQL/PgAdmin | `docker-compose.yml`, `application.properties` |
| 5 query side | `query/{entities,repositories,handlers,queries,controllers}` |
| 6 SSE | `AccountQueryController.watch`, `QueryUpdateEmitter` in `AccountEventHandler` |
| 7 Axon Server | `docker-compose.yml` (8024), `pom.xml`, `axon.axonserver.servers` |

Business rules (AccountAggregate): initial balance >= 0, account must be ACTIVATED to credit/debit,
amount > 0, sufficient balance for a debit, status change must differ from current status.
A new account emits AccountCreatedEvent then AccountActivatedEvent.
