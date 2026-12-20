# 🛡️ Fault-Tolerant API Gateway

A **Java 21** and **Spring Boot** backend project demonstrating how an API gateway handles slow responses, temporary errors, and service outages gracefully using **Resilience4j** 

Instead of letting a failing downstream service hang threads or break the request flow, this gateway protects outgoing calls with timeouts, retries, and a circuit breaker 

---

## 🛠️ Tech Stack
* **Java 21** & **Spring Boot**
* **Spring `RestClient`** – HTTP client for downstream service calls
* **Resilience4j** – Circuit Breaker & Retry patterns
* **JUnit 5 & Mockito** – Unit and integration testing
* **Maven Wrapper** (`mvnw`) & **SLF4J**

---

## ⚡ Key Technical Features
* ⏱️ **Configured Timeouts:** Limits how long `RestClient` waits for a slow upstream response so threads are not blocked indefinitely 
* 🔄 **Retry Mechanism:** Automatically retries transient server or connection failures up to a configured attempt limit 
* 🔌 **Circuit Breaker:** Tracks failure rates over a sliding window; once failures cross the threshold, it trips to `OPEN` and fails fast instead of overwhelming an unhealthy backend
* 🚨 **Structured Fallbacks (`HTTP 503`):** Catches downstream exceptions and open-circuit states to return a clean JSON error payload instead of raw stack traces
* ⚙️ **Externalized Config:** Keeps downstream URLs and Resilience4j rules configurable in `application.properties` / `application.yml`

---

## 🔄 Request Flow
For straightforward local setup and testing, both the gateway and a simulated downstream User Service run within the same Spring Boot application

```text
Client (GET /users)
   │
   ▼
GatewayController
   │
   ▼
GatewayService  ──► [ Circuit Breaker + Retry ]
   │
   ▼
UserServiceClient (Spring RestClient + Timeout)
   │
   ▼
Simulated Backend (GET /api/users)
Use code with caution.

🌐 API Endpoints


GET /users (Gateway Endpoint)

Fetches user data through the resilience layer. [1] (https://github.com/anishdeshpande999-dev/fault-tolerant-api-gateway.git)
• Success (200 OK):json
[
  { "id": 1, "name": "Anish" },
  { "id": 2, "name": "Kaustubh" },
  { "id": 3, "name": "Ashwin" }
]
Use code with caution.
• Backend Down / Circuit Open (503 Service Unavailable):json
{
  "title": "Service Unavailable",
  "status": 503,
  "detail": "User Service is temporarily unavailable"
}
Use code with caution.

GET /api/users (Simulated Backend)

Internal endpoint acting as the upstream user service. [1] (https://github.com/anishdeshpande999-dev/fault-tolerant-api-gateway.git)

🧪 Automated Testing

Includes 9 passing tests covering controller endpoints, service-level mocking, fallback handling, and circuit breaker state transitions 
(CLOSED → OPEN): [1] (https://github.com/anishdeshpande999-dev/fault-tolerant-api-gateway.git)
bash
# Windows
mvnw.cmd clean test

# Linux / macOS
./mvnw clean test
Use code with caution.

▶️ Running Locally

1. Clone the repositorybash
git clone https://github.com
cd fault-tolerant-api-gateway
Use code with caution.
2. Start the applicationbash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
Use code with caution.
3. Test the endpoint
Open http://localhost:8080/users in your browser or run:bash
curl -i http://localhost:8080/users
Use code with caution.

📌 Project Note
Built as a hands-on learning project to understand backend error handling, Resilience4j basics, and testing.
