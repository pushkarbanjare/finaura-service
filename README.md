# FinAura Service

A standalone Java/Spring Boot microservice that consumes expense-categorization jobs from a Redis queue and uses a Groq LLM to automatically assign the correct spending category and is built to work alongside [***FinAura***](https://github.com/pushkarbanjare/finaura), a personal finance tracker.

**Health check:** [***FinAura Service***](https://finaura-service.onrender.com/actuator/health)

## What it does
[***FinAura***](https://github.com/pushkarbanjare/finaura) pushes a job to a Redis list whenever a user adds or edits an expense. This service:

1. Blocks on the Redis queue (`BLPOP`) waiting for new jobs.
2. On receiving one, sends the expense details to a Groq LLM to classify it into a spending category.
3. Caches the result by a normalized item+merchant lookup key, so repeated items don't re-query the LLM.
4. Writes the resolved category back to the shared MongoDB `expenses` collection and marks the expense `COMPLETED`.

Runs as a background worker thread alongside a minimal Spring Boot web layer (used only for the health check endpoint).

## Tech Stack
- **Language/Runtime:** Java 21
- **Framework:** Spring Boot 3.5.15
- **Build tool:** Maven
- **Database:** MongoDB (Spring Data MongoDB)
- **Queue:** Redis (Jedis client)
- **LLM:** Groq API
- **Monitoring:** Spring Boot Actuator (`/actuator/health`)
- **Containerization:** Docker (multi-stage build)
- **Deployment:** Render

## Getting Started
```bash
git clone https://github.com/pushkarbanjare/finaura-service.git
cd finaura-service
```

Create a `.env` file with:
```
MONGO_URI=
REDIS_HOST=
REDIS_PORT=
REDIS_PASSWORD=
REDIS_SSL=
GROQ_API_KEY=
```

Run locally:
```bash
./mvnw spring-boot:run
```

Or with Docker:
```bash
docker build -t finaura-service .
docker run --env-file .env -p 8080:8080 finaura-service
```

## Related
[***FinAura***](https://github.com/pushkarbanjare/finaura) is the Next.js app that this service supports.