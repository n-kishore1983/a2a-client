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
    Connections <-->|A2A JSON-RPC| Car[Car Search Agent]
    Connections <-->|A2A JSON-RPC| Payment[Payment Agent]
```

At startup, the client discovers each configured remote agent through its
agent card. The agent names and descriptions are provided to the chat model,
which can call the `sendMessage` tool to delegate work and use the returned
text in its response.

## Remote agents

- **Flight Search Agent**: handles flight-search requests.
  Configured at `http://localhost:8084/flight-search-agent/a2a/`.
- **Car Search Agent**: handles rental car search requests.
  Configured at `http://localhost:8085/car-search-agent/a2a/`.
- **Payment Agent**: handles payment-related requests.
  Configured at `http://localhost:8086/payment-agent/a2a/`.

These are separate services, not part of this project. Their agent cards
describe their actual capabilities; they must be running and reachable when
the client starts. Agent URLs are configured in
`src/main/resources/application.yaml`.

## Example: flight search and payment

The following request illustrates how the host agent can coordinate both
services. The caller sends one natural-language request to the client:

```text
Please search for one-way flights from DFW to ORD on December 20, 2026.
Find the lowest priced flight and make a payment for the booking.
While making payment, send metadata with the flight booking ID, a passenger
count of 1, the payment method pm_card_visa, and the route. Use the values
from the flight search agent response.
```

In the observed example, the flow was:

1. The controller passes the request to the Spring AI chat client.
2. The model calls `sendMessage` to ask the Flight Search Agent for flights.
3. Using the flight agent's response, the model identifies the lowest-priced
   option and delegates the payment request to the Payment Agent, including
   the booking ID, passenger count, payment method, and route as metadata.
4. The host combines the agents' results into a response containing flight
   details, booking confirmation, and a payment intent ID.

```mermaid
sequenceDiagram
    actor User
    participant Host as A2A Client
    participant Model as OpenAI Chat Model
    participant Flight as Flight Search Agent
    participant Payment as Payment Agent

    User->>Host: POST /a2a-client/ask with flight and payment request
    Host->>Model: Request and discovered agent descriptions
    Model->>Host: sendMessage to Flight Search Agent
    Host->>Flight: Search for flights
    Flight-->>Host: Flight options and booking details
    Host-->>Model: Flight agent response
    Model->>Host: sendMessage to Payment Agent with metadata
    Host->>Payment: Payment request
    Payment-->>Host: Payment result and intent ID
    Host-->>Model: Payment agent response
    Model-->>Host: Combined response
    Host-->>User: Flight details, booking confirmation, payment intent ID
```

This sequence is an example, not a hard-coded workflow: the model decides
which tools to call based on the request and agent descriptions. The exact
response depends on the remote agents.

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
  -d 'Please search for one-way flights from DFW to ORD on December 20, 2026. Find the lowest priced flight and make a payment for the booking. While making payment, send metadata with the flight booking ID, a passenger count of 1, the payment method pm_card_visa, and the route. Use the values from the flight search agent response.'
```
