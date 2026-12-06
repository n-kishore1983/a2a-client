# A2A Client

This Spring Boot application acts as a host agent that coordinates requests
across specialized remote agents using the Agent2Agent (A2A) protocol. It uses
Spring AI and an OpenAI chat model to interpret a request and delegate tasks
to an appropriate agent.

## Design

```mermaid
flowchart LR
    User[Client] -->|POST /a2a-client/ask| Controller[A2A Controller]
    Controller --> Chat[Spring AI ChatClient]
    Chat <-->|Prompt and tool calls| OpenAI[OpenAI]
    Chat <-->|sendMessage tool| Connections[Remote Agent Connections]
    Connections <-->|A2A JSON-RPC| Flight[Flight Search Agent]
    Connections <-->|A2A JSON-RPC| Payment[Payment Agent]
```

At startup, the client discovers each configured remote agent through its
agent card. The agent names and descriptions are provided to the chat model,
which can call the `sendMessage` tool to delegate work and use the returned
text in its response.

## Remote agents

- **Flight Search Agent**: handles flight-search requests.
  Configured at `http://localhost:8084/flight-search-agent/a2a/`.
- **Payment Agent**: handles payment-related requests.
  Configured at `http://localhost:8086/payment-agent/a2a/`.

These are separate services, not part of this project. Their agent cards
describe their actual capabilities; they must be running and reachable when
the client starts. Agent URLs are configured in
`src/main/resources/application.yaml`.

## Running

Requires Java 21, an OpenAI API key, and the configured remote agents.

```bash
export OPENAI_API_KEY=your-api-key
./mvnw spring-boot:run
```

Send a request to the client:

```bash
curl -X POST http://localhost:8087/a2a-client/ask \
  -H 'Content-Type: text/plain' \
  -d 'Find a flight for my trip'
```
