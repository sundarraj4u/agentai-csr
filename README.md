### AARITH Builds 
#AI Enterprise Agent (Spring Boot + LangChain4j + Azure)

This repository contains a secure, highly-observable AI Agent utilizing the LangChain4j framework. 

## Capabilities
* **Stateful Memory**: Utilizes `MessageWindowChatMemory` mapped to unique session IDs.
* **Function Calling**: LLM detects when external data is needed and securely invokes internal Java methods (`@Tool`).
* **Azure Key Vault**: Credentials are fetched dynamically using Azure Managed Identity (Zero password rotation required).
* **Observability**: Azure Application Insights tracks custom metrics including Token Usage, latency, and Tool input payloads.
* **Resilience**: Implements Spring `@Retryable` with exponential backoff and `@Recover` for graceful degradation against non-deterministic LLM behavior.

## Pre-Requisites
1. Java 21 LTS installed.
2. Gradle 8.7+ installed (or use the included Gradle wrapper), or Docker.
3. Azure CLI (`az login` with access to the KeyVault).

## Local Environment Configuration
Because the app relies on Azure Managed Identity, log in to your Azure CLI before running locally:
```bash
az login

# Build the project
./gradlew build

# Run the project
./gradlew bootRun
```

To build and run in the official Gradle/JDK 21 container (no wrapper distribution download):
```bash
docker build -t ai-agent-service .
docker run --rm -p 8080:8080 ai-agent-service
```

For a TLS-inspecting proxy, provide its trusted root CA as a BuildKit secret:
```bash
docker build --secret id=proxy_ca,src=/path/to/proxy-root-ca.pem -t ai-agent-service .
```

Docker uses the daemon's configured DNS. If builds inside Docker cannot resolve
Gradle or Maven repositories, configure DNS on the Docker daemon or host rather
than hard-coding a public DNS server in the project.

### Testing the agent
Run the test suite and enforce 100% JaCoCo coverage locally with:
```bash
./gradlew clean check
```

The `Build and Test` check runs for pull requests and must pass before a release
can be published. To block pull-request merges when tests or coverage fail,
configure the repository's branch protection rule or ruleset to require the
`Build and Test` status check.

# 1. Ask a normal question
curl -X POST http://localhost:8080/api/chat/session-123 \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello! What can you do?"}'

# 2. Trigger the Database Tool
curl -X POST http://localhost:8080/api/chat/session-123 \
  -H "Content-Type: application/json" \
  -d '{"message": "Can you check the balance for john@example.com?"}'


git init
git remote add origin git@gitlab.com:your-company/ai-agent-service.git
git add .
git commit -m "feat: Initial commit of Spring Boot Langchain4j Agent"
git push -u origin main
