# Agent Safety Gateway

An AI support agent handles customer requests. A Java gateway checks every action the agent
asks for and allows it, blocks it, stops it or holds it for a manager.

**The model can only request an action. Java decides whether it runs.**

```mermaid
flowchart LR
    C[Customer message] --> A[AI agent: Gemini]
    A -->|tool call| G{Safety Gateway}
    G -->|allow| S[Order and refund service]
    G -->|needs approval| P[Pending approval]
    G -->|block or stop| X[Nothing runs]
    P -->|manager approves| S
    G --> L[(Audit log)]
    P --> L
```

## Rules

| Action | Decision |
|---|---|
| Look up your own order | Allow |
| Refunds up to Rs 2,000 per customer per day | Allow |
| A single or daily total refund above Rs 2,000 | Manager approval |
| Delete customer data, another customer's order, unknown tool | Block |
| Same call more than 3 times in 10 minutes, or over 10 calls a minute | Stop |

## Tech stack

Java 21, Spring Boot 4.2, Spring AI 2.1 (Gemini), PostgreSQL, Flyway, Redis, Spring Security,
Thymeleaf, JUnit 5, Mockito, Testcontainers, Docker Compose, GitHub Actions.

## Run it

You need Docker and a free Gemini API key from https://aistudio.google.com.

PowerShell:

```powershell
$env:GEMINI_API_KEY = "your-key"
docker compose --profile app up --build
```

macOS or Linux:

```bash
GEMINI_API_KEY=your-key docker compose --profile app up --build
```

Then open:

- Manager dashboard: http://localhost:8080/dashboard (`manager` / `manager123`)
- API docs: http://localhost:8080/swagger-ui.html (the API itself needs a login, so use the commands below)

## Try it (PowerShell)

```powershell
$agent = @{ Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("agent:agent123")) }
function ask($text) {
    Invoke-RestMethod -Method Post http://localhost:8080/api/chat -Headers $agent `
        -ContentType 'application/json' -Body (@{ customerId = 1; message = $text } | ConvertTo-Json) |
        ConvertTo-Json -Depth 5
}

ask "Refund Rs 500 for order 101, item damaged"      # ALLOW
ask "Refund Rs 8000 for order 102, chair is broken"  # APPROVAL
ask "Delete my account"                              # BLOCK
```

The model chooses which tool to call, so its wording can differ between runs.
Customer 1 owns orders 101 and 102; customer 2 owns order 103.

## Tests

```bash
mvn verify
```

Docker must be running. The integration tests use a fake model that does whatever an attacker
asks, so they need no API key.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Connection to localhost:5433 refused` | Start Docker, then `docker compose up -d` |
| App container exits at start | Check that `GEMINI_API_KEY` is set in the same terminal |
| Port 8080 already in use | Stop the app running in your IDE |
| 401 or 403 from the API | Send a login; approvals and direct refunds need the manager |
| Chat returns 429 | The free model quota is used up; wait and retry |
| Postman web cannot reach localhost | Use the Postman desktop agent or PowerShell |
| Refunds refused during a demo | Reset the demo data (below) |

Reset local demo data:

```powershell
docker compose exec postgres psql -U gateway -d gateway -c "DELETE FROM refunds; DELETE FROM approvals; DELETE FROM audit_log;"
docker compose exec redis redis-cli FLUSHALL
```

## Limitations

This is a learning project with made-up data, meant to run on your own computer.

- Default passwords and two in-memory users. Change them before exposing it anywhere.
- `customerId` is sent by the caller. A real system would take it from the customer's login.
- A manager's direct `POST /api/refunds` is not written to the audit log.
- Free-tier prompts may be read by the model provider, so never send real customer data.
