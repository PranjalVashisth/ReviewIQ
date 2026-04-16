# ReviewIQ

ReviewIQ is an asynchronous AI-assisted code review platform built as a microservice-style Spring Boot system. It accepts code submissions, queues them, processes them in the background, stores results in PostgreSQL, and exposes status and retry APIs.

## Architecture

`api-service` accepts review requests and persists jobs.

`worker-service` consumes queued jobs, invokes the AI analyzer, and updates job status.

`ai-service` contains the review engine abstraction. It supports two modes:

- OpenAI mode when `OPENAI_API_KEY` is configured
- Heuristic fallback mode when no key is configured or the provider call fails

`dashboard-service` is a lightweight web UI for submitting review jobs, monitoring status, and retrying failures.

## Tech Stack

- Java 17
- Spring Boot 3
- PostgreSQL
- RabbitMQ
- HTML/CSS/JavaScript dashboard
- Docker Compose
- JUnit 5 / Mockito

## Project Structure

```text
reviewiq/
├── api-service/
├── worker-service/
├── ai-service/
├── dashboard-service/
├── docker-compose.yml
├── pom.xml
└── .env.example
```

## API Endpoints

- `POST /api/v1/reviews`
- `GET /api/v1/reviews`
- `GET /api/v1/reviews/{id}`
- `POST /api/v1/reviews/{id}/retry`

Example create request:

```json
{
  "repositoryName": "reviewiq-demo",
  "branchName": "main",
  "language": "java",
  "sourceCode": "public class Demo { public static void main(String[] args) { System.out.println(\"hi\"); } }"
}
```

## Local Run

1. Copy `.env.example` to `.env` if you want custom values.
2. If you want real AI reviews, set these values in `.env`:

```env
OPENAI_API_KEY=your_key_here
OPENAI_MODEL=gpt-4.1-mini
REVIEWIQ_AI_PROVIDER=auto
```

3. Start infrastructure:

```bash
docker compose up postgres rabbitmq -d
```

4. Start the AI service:

```bash
cd ai-service
mvn spring-boot:run
```

5. Start the worker service:

```bash
cd worker-service
mvn spring-boot:run
```

6. Start the API service:

```bash
cd api-service
mvn spring-boot:run
```

7. Open the dashboard:

```text
http://localhost:3000
```

8. Or create a review from the terminal:

```bash
curl -X POST http://localhost:8080/api/v1/reviews \
  -H "Content-Type: application/json" \
  -d '{
    "repositoryName": "reviewiq-demo",
    "branchName": "main",
    "language": "java",
    "sourceCode": "public class Demo { public static void main(String[] args) { System.out.println(\"hi\"); } }"
  }'
```

RabbitMQ management UI runs at `http://localhost:15672` with the default guest credentials.

## Full Docker Run

```bash
docker compose up --build
```

## What Is Already Implemented

- Async queue-driven review flow
- Persistent job storage
- Retry endpoint
- Review dashboard with live refresh
- Failure handling and max retry logic
- Health-ready Spring Boot services
- OpenAI-backed review mode with heuristic fallback
- Containerization

## How To Tell Which AI Mode Ran

The review summary starts with either:

- `[OpenAI]` when ReviewIQ used the OpenAI API
- `[Heuristic]` when ReviewIQ used the local fallback engine

If OpenAI was configured but unavailable, the summary also mentions that fallback was triggered.
