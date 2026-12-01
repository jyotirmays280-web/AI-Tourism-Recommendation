# AI Tourism Recommendation

This project is a basic Spring Boot application structure for an AI tourism recommendation service.

## Architecture

- `controller` - REST API endpoints
- `service` - business logic
- `repository` - database access layer
- `entity` - JPA entities
- `config` - future configuration classes
- `dto` - request/response models

## Run locally

```bash
mvn spring-boot:run
```

The app exposes a basic REST API at `/api/recommendations` and uses an in-memory H2 database.
#spring.ai.openai.api-key=[REDACTED]
#spring.ai.openai.api-key=[REDACTED]