# DeskMate: Spring AI production course syllabus

Dec 21, 2026 · @Ashish Jha

## How this course works

You build one app, DeskMate, from an empty repo to a production deployment, learning Spring AI 2.1 one lesson at a time.

The goal: design, build, secure, test and run LLM features in Spring Boot apps, and defend every choice in a design review or interview. LLM theory appears only where a Spring AI decision depends on it.

Every lesson has the same shape:

1. **Problem**: what DeskMate needs next, and why.
2. **Concept**: how Spring AI models it, compared with Spring parts you already know.
3. **Decision**: the options, the one we pick, and the reason.
4. **Bad way vs good way**: the tempting shortcut, what breaks in production, and the fix.
5. **Other situations**: when you would choose differently.
6. **Build**: you write the code; I review it.
7. **Done when**: a test or check that proves it works.
8. **Check question**: one question before the next lesson.

Ground rules:

- Versions: Spring AI 2.1.x on Spring Boot 4.2 and Java 25. Spring AI moves fast, so each lesson’s API is checked against the current reference docs before it is taught.
- One lesson at a time. The next starts once you answer the check question.
- API only, no frontend. You test with the IntelliJ HTTP client or curl; a UI adds work without teaching Spring AI.
- The MovieMate warm-up lesson is redone inside DeskMate, so everything lives in one codebase.

**One syllabus, two copies.** This doc and `docs/course/syllabus.md` in the DeskMate repo always say the same thing. Every change is made to both, so either one is the syllabus.

## The DeskMate project

DeskMate is a multi-tenant AI helpdesk. Software companies sign up as tenants and load their help docs. Their customers then get grounded answers, ticket help and escalation.

The project is small, but it forces every core Spring AI feature into one codebase. It also brings the hard production problems with it: tenant data leaks, prompt injection through documents, and runaway model costs.

Seed data: two fictional tenants, **Northwind Billing** (invoicing software) and **PixelForge** (a design tool). Each gets about 20 help articles in Markdown and PDF. Two tenants is the minimum needed to prove isolation.

| User | What they do | Role |
| --- | --- | --- |
| Customer | Asks questions, attaches screenshots, gets answers with citations | CUSTOMER |
| Support agent | Works tickets, approves actions the assistant proposes | AGENT |
| Tenant admin | Uploads and updates help docs, sees usage and cost | TENANT\_ADMIN |
| MCP client | An AI tool (IDE or desktop assistant) that calls DeskMate’s ticket tools | Service account |

What DeskMate does by the end:

1. Answers from the tenant’s own docs with citations, or says clearly that it doesn’t know.
2. Holds multi-turn conversations that survive restarts.
3. Returns typed replies (answer, citations, confidence, suggested action) a frontend can render.
4. Reads error screenshots attached to a question.
5. Looks up, creates and escalates tickets, with agent approval before any write.
6. Triages new tickets with a workflow, and solves complex cases with an agent.
7. Exposes its ticket tools over MCP, and uses an external status-page MCP server.

Out of scope: frontend, billing, and model training or fine-tuning.

## Architecture at a glance

![Every request passes the security edge before any model call](images/architecture.png)

*DeskMate architecture · 4 clients, 4 modules, 4 backing services*

Every request is authenticated, assigned a tenant and rate-limited before it reaches a module. Every model, database and tool call is traced.

## Tech stack and why

Each choice is the simplest one that holds up in production. The last column says when you would pick something else.

| Area | Choice | Why | Choose differently when |
| --- | --- | --- | --- |
| Language | Java 25 (LTS) | Virtual threads handle thousands of slow, blocking model calls in plain imperative code. Since Java 24, `synchronized` no longer pins them. | Your platform is on Java 21: still fine, but watch for pinning |
| Framework | Spring Boot 4.2 + Spring AI 2.1.x | Spring AI 2.1 is built on Boot 4.2 | Stuck on Boot 4.1: use Spring AI 2.0.x |
| Web stack | Spring MVC + virtual threads | The same scalability as WebFlux for I/O waits, with simpler debugging; SSE streaming still works | The app is already reactive end to end: WebFlux |
| Database | PostgreSQL + pgvector | One database for tenants, tickets, session events and vectors: one backup, one transaction, SQL filters on vectors | Tens of millions of vectors, or vector-specific features: Qdrant, Milvus or OpenSearch |
| Migrations | Flyway | Schema and vector index changes are versioned and reviewed | Your org standardised on Liquibase |
| Cache and limits | Redis | Rate-limit buckets and caches shared across app instances | A single instance: Caffeine in memory |
| Auth | Keycloak (OAuth2, OIDC, JWT) | Real tokens with a tenant claim, the same shape as Cognito or Okta in production | AWS only: Amazon Cognito |
| Models | A hosted provider in dev, Amazon Bedrock in prod, Ollama locally | Spring AI lets one codebase switch provider by profile; the eval suite proves each switch is safe | Data must never leave your network: self-hosted models only |
| Tests | JUnit 5, Testcontainers, Spring Boot Docker Compose support | Tests hit real Postgres, Redis and Keycloak, not mocks that hide bugs | Pure unit logic: plain JUnit |
| Observability | Micrometer + OpenTelemetry into Grafana | Spring AI emits observations natively, so app and AI metrics share one stack | You need prompt-level LLM analytics: add Langfuse or similar |
| Structure | Modular monolith, packaged by feature | Clear boundaries (chat, knowledge, tickets, tenants, eval) without distributed-system cost | A module needs separate scaling or its own team: extract it as a service |
| Background work | DB-backed job table + virtual-thread workers | Ingestion survives restarts and reports status, with no new infrastructure | High volume or many consumers: Kafka |

## Course map

The course has 42 lessons in 12 phases. Each phase leaves DeskMate working and adds one capability.

| Phase | Lessons | DeskMate gains | Backend skills alongside |
| --- | --- | --- | --- |
| 0. Backend foundation | 3 | Running skeleton, tenants, login | Docker Compose, Flyway, OAuth2 JWT, ProblemDetail |
| 1. Talking to the model | 6 | Typed, streamed, multimodal answers | Prompt versioning, SSE, upload validation |
| 2. Evaluation from day 1 | 2 | A quality test suite in CI | Testcontainers, CI gates |
| 3. Sessions and context | 2 | Multi-turn conversations | IDOR prevention, token budgets |
| 4. Embeddings and vector store | 2 | Semantic search over help docs | Index design, HNSW tuning |
| 5. RAG | 5 | Grounded answers with citations | Async jobs, idempotency, data isolation |
| 6. Tools and MCP | 5 | Ticket actions, MCP server and client | Idempotency keys, human approval, service auth |
| 7. Security and AI safety | 5 | Hardened against attacks and leaks | Threat modelling, rate limiting, PII handling, audit |
| 8. Performance, caching, cost | 4 | Fast, cheap, survives provider outages | Caching layers, circuit breakers, quotas |
| 9. Workflows and agents | 3 | Ticket triage and a support agent | State machines, checkpoints |
| 10. Observability | 2 | Dashboards, alerts, a feedback loop | Tracing, SLOs, metric cardinality |
| 11. Deployment | 3 | Live on AWS with Bedrock | ECS, RDS, IAM, Terraform, Secrets Manager |

Why this order: security and tenancy come first because they shape every AI call. Evaluation comes before memory and RAG, so each later change is measured, not eyeballed. Safety comes after RAG and tools, because that is when untrusted text starts reaching the prompt.

## Phase 0: Backend foundation

Phase 0 builds the non-AI skeleton first, because tenant identity and security decide how every AI feature is written.

1. **0.1 Project skeleton and local stack**
   - Build: a Boot 4.2 app with the Spring AI BOM, feature packages, and Docker Compose running Postgres with pgvector, Redis and Keycloak.
   - Why: every later lesson runs against real infrastructure started by one `docker compose up`.
   - Bad way → good way: controllers calling `ChatClient` directly → an `assistant` service boundary, so models, prompts and advisors change without touching the web layer.
2. **0.2 Tenants and data model**
   - Build: tenants, users, tickets and documents tables via Flyway, `tenant_id` on every row, both tenants seeded.
   - Why: isolation has to exist before the first prompt, because AI features read this data.
   - Bad way → good way: tenant id from a header or query parameter → tenant id only from the verified JWT, held in a request-scoped context, with Postgres row-level security as a second wall.
   - Other situations: strict regulatory isolation → a schema or database per tenant.
3. **0.3 Security baseline**
   - Build: OAuth2 resource server against Keycloak, roles, method security, input validation, ProblemDetail errors, secrets from the environment.
   - Bad way → good way: API keys in `application.properties` and stack traces in responses → secrets kept out of git, and uniform error bodies that reveal no internals.

Exit check: an integration test proves a Northwind customer token cannot read any PixelForge row.

## Phase 1: Talking to the model

Phase 1 covers one model call completely: how to send it, shape its output, stream it and wrap it.

1. **1.1 ChatClient fundamentals**
   - Build: a shared `ChatClient` bean with DeskMate’s system rules. `/ask` returns text, and a debug view shows token usage and finish reason.
   - Why: `ChatClient` is to `ChatModel` what `RestClient` is to a raw HTTP client: one fluent API over many providers.
   - Bad way → good way: a new client per request and blind trust in `content()` → one immutable bean, finish reason checked, timeouts set.
2. **1.2 Prompts as code**
   - Build: prompt templates in `resources/prompts`, versioned and parameterised, with user text kept in the user role.
   - Bad way → good way: string concatenation scattered across services → template files reviewed like code, with the prompt version recorded on each response.
3. **1.3 Structured output**
   - Build: a `DeskMateReply` record (answer, citations, confidence, suggested action) through `entity()`, provider-native schemas, and validation with bounded self-correction.
   - Why: the frontend and later workflow steps need data, not prose.
   - Bad way → good way: regex over the model’s JSON → schema-driven mapping plus validation, with refusals and filtered content handled as typed exceptions.
4. **1.4 Streaming**
   - Build: `/ask/stream` over Server-Sent Events, cancelling the model call when the client disconnects.
   - Bad way → good way: streaming everything, typed JSON included → stream free text to people, use `call()` for internal typed steps.
   - Other situations: batch and back-office jobs never need streaming.
5. **1.5 Multimodal input**
   - Build: a customer attaches an error screenshot, and the model reads it with the question.
   - Bad way → good way: forwarding any upload as-is → check type, size and dimensions, strip metadata, and keep file bytes out of logs.
6. **1.6 Advisors**
   - Build: the logging advisor, then your own advisor that tags each call with its tenant and records token usage.
   - Why: advisors are to `ChatClient` what filters are to Spring MVC: ordered, reusable logic around every call.
   - Bad way → good way: pre- and post-call logic copied into each service → small ordered advisors with one job each.

Exit check: `/ask` returns a valid `DeskMateReply`, streaming works, and every call logs its tenant and token count.

## Phase 2: Evaluation from day 1

Evaluation comes before memory and RAG, so every later change is measured against a baseline instead of judged by eye.

1. **2.1 Golden set and AI tests**
   - Build: 30 to 50 versioned question and expected-fact pairs per tenant, and JUnit tests using Spring AI’s evaluators (relevancy, fact checking) with an LLM as judge.
   - Why: model output varies run to run, so ordinary equality assertions don’t work.
   - Bad way → good way: asserting exact strings, or “it looked fine” → assert structure, required facts, and a pass rate over several runs.
2. **2.2 Quality gates in CI**
   - Build: a CI job that runs the suite against Testcontainers, fails below a threshold, and reports cost and latency per run.
   - Other situations: an expensive full suite runs nightly, and a small smoke set runs on every pull request.

Exit check: changing a prompt produces a before-and-after score.

## Phase 3: Sessions and context management

Models keep no state between calls, so Phase 3 makes DeskMate remember conversations without growing cost or leaking them between users.

1. **3.1 Sessions**
   - Build: the Spring AI 2.1 Session API with its JDBC store in Postgres, and session ids issued by the server and bound to tenant and user.
   - Why the Session API: in 2.1 it replaces `ChatMemory`, which is deprecated and due for removal in 3.0. You will still meet `ChatMemory` in older code and tutorials.
   - Bad way → good way: trusting a session id sent by the client, so anyone can read anyone’s chat → an ownership check on every access.
2. **3.2 Context window management**
   - Build: a token budget per request, turn-aware compaction, and recall of compacted turns through a search tool.
   - Bad way → good way: resending the full history forever, so cost and latency grow every turn and answer quality drops → compaction triggers and strategies that never cut a tool call in half.

Exit check: a 40-turn conversation stays within its token budget and still recalls a detail from turn 2.

## Phase 4: Embeddings and vector store

Phase 4 turns help articles into vectors and searches them. This is the base layer RAG sits on.

1. **4.1 Embeddings**
   - Build: embed articles in batches with an `EmbeddingModel`, storing the model name and dimension with each vector.
   - Bad way → good way: switching embedding models without re-embedding (old and new vectors can’t be compared) → the model version kept in metadata, and a re-embed job on every change.
2. **4.2 Vector store with pgvector**
   - Build: `PgVectorStore` with an HNSW index, metadata, and similarity search using top-K, a similarity threshold and filter expressions.
   - Bad way → good way: no threshold, so search always returns K results even when they are junk → a threshold tuned against the golden set.
   - Other situations: very large corpora, or a need for hybrid ranking built in → a dedicated vector database.

Exit check: searching “refund an invoice” as Northwind returns Northwind’s refund article first, and nothing from PixelForge.

## Phase 5: RAG

Phase 5 makes every answer come from the tenant’s own docs, safely, and measures how good retrieval is.

1. **5.1 Ingestion pipeline**
   - Build: upload, then a job that reads (PDF, Markdown), cleans, splits with overlap, adds metadata (tenant, document, version, section), embeds and stores, with a status endpoint.
   - Bad way → good way: ingesting inside the HTTP request, and duplicate chunks on every re-upload → an async job, a content hash, and chunks replaced per document version.
2. **5.2 Naive RAG**
   - Build: `QuestionAnswerAdvisor` on the chat client, answers that cite their source chunks, and “I don’t know” when nothing relevant is found.
   - Why start simple: the plain version shows exactly where retrieval fails, which tells you what to add next.
3. **5.3 Modular RAG**
   - Build: `RetrievalAugmentationAdvisor` with query rewriting from the conversation, multi-query expansion, reranking, and a custom retriever that adds keyword (full-text) search.
   - Bad way → good way: adding every technique at once → add one, measure it on the golden set, and keep it only if scores rise.
4. **5.4 RAG security and multi-tenancy**
   - Build: a retriever wrapper that always applies the tenant filter from the security context, document-level access tags, and tests that try to cross tenants.
   - Bad way → good way: letting the prompt or the model choose the filter → the filter enforced in code the model can’t reach.
   - Also covered: poisoned documents carrying hidden instructions, a preview of Phase 7.
5. **5.5 RAG evaluation**
   - Build: retrieval metrics (hit rate and recall at K) plus answer faithfulness, then tuning chunk size, overlap and top-K from the numbers.

Exit check: golden-set faithfulness above an agreed threshold, and zero cross-tenant hits.

## Phase 6: Tools and MCP

Phase 6 lets DeskMate act on tickets. The model proposes actions; your code decides what actually runs.

1. **6.1 The tool loop by hand**
   - Build: one tool round trip with `ChatModel`, handling the model’s tool-call request yourself.
   - Why: once you have seen what the automatic loop does, debugging it is much faster.
2. **6.2 Tools with `@Tool`**
   - Build: look up, create and escalate tickets, with tenant and user passed through the tool context, never as model arguments.
   - Bad way → good way: a `tenantId` parameter the model fills in → identity from the server side only, validated arguments, and an idempotency key on create.
3. **6.3 Tool safety**
   - Build: per-tool and per-turn call limits, and write tools marked as needing confirmation so an agent approves them before they run.
   - Bad way → good way: the model creating or closing tickets unchecked (excessive agency) → read tools run freely, write tools wait for approval.
4. **6.4 MCP server**
   - Build: the ticket tools exposed as an MCP server over streamable HTTP, secured with OAuth2.
   - Why: one tool definition then serves your own app and any MCP-capable AI client.
5. **6.5 MCP client**
   - Build: a small second app, a status-page MCP server, which DeskMate consumes with an allow-list of tools.
   - Bad way → good way: trusting remote tool names and descriptions → treating them as untrusted input, allow-listing tools, and using tool search once the list grows large.

Exit check: a customer asks “is my ticket fixed?” and gets the live status, while ticket creation waits for an agent’s approval.

## Phase 7: Security, multi-tenancy and AI safety

Phase 7 attacks DeskMate on purpose and then closes each hole, covering both classic API threats and AI-specific ones.

1. **7.1 Threat model**
   - Build: a threat model of DeskMate against the OWASP Top 10 for LLM applications and the OWASP API Security Top 10, ranked by impact.
   - Why: you can only defend what you have listed. The rest of the phase works through that list.
2. **7.2 Prompt injection**
   - Build: attack DeskMate directly through chat, then indirectly through a poisoned help doc and a malicious tool result. Defend with role separation, clearly marked untrusted content, least-privilege tools and approval for writes.
   - Key point: injection cannot be fully prevented, so design to limit what a successful one can do.
3. **7.3 Guardrails and hallucination control**
   - Build: input and output guardrails, topic limits, refusal handling, and “cite or abstain” with confidence thresholds.
   - Bad way → good way: a prompt that says “don’t hallucinate” → grounding, citations checked against the retrieved chunks, and abstaining when unsure.
4. **7.4 Abuse and attack hardening**
   - Build: rate limits per user and per tenant (Bucket4j on Redis), token quotas per tenant, request and upload size limits, SSRF-safe URL handling, security headers, and dependency scanning.
   - Why: a single script can run up a large model bill in minutes (“denial of wallet”).
5. **7.5 Data protection and audit**
   - Build: PII redaction before prompts and logs, a retention policy, delete-my-data across sessions and vectors, and an audit log of every tool action.
   - Other situations: regulated data such as health or finance → check each provider’s data-retention terms, or keep it on Bedrock or self-hosted models.

Exit check: the attack tests from 7.2 and 7.4 run in CI and pass.

## Phase 8: Performance, caching, cost and resilience

Phase 8 makes DeskMate fast and cheap, and keeps it useful when a model provider is slow or down.

1. **8.1 Latency and concurrency**
   - Build: virtual threads, HTTP client pool sizing, a timeout per call type, and concurrency limits around model calls.
   - Bad way → good way: one global timeout and unbounded parallel calls → per-operation timeouts and a bulkhead, so a slow model can’t exhaust the app.
2. **8.2 Caching layers**
   - Build: Spring Cache on Redis for tenant config and ticket lookups, an embedding cache, a semantic cache for repeated questions, and provider prompt caching for the fixed system prompt.
   - Bad way → good way: one global semantic cache, so tenant A gets tenant B’s answer and stale answers survive doc updates → keys scoped to tenant and doc version, TTLs, and no caching of personal or tool-based answers.
3. **8.3 Resilience**
   - Build: retries with backoff only for retriable errors, a circuit breaker, fallback to a second model, and a graceful “I’ll open a ticket for you” answer.
4. **8.4 Cost engineering**
   - Build: token cost per tenant from usage metadata, a cheap model for classification and a strong one for answers, output limits, and cost alerts.

Exit check: a simulated provider outage degrades gracefully, and cost per conversation is visible per tenant.

## Phase 9: Workflows and agents

Phase 9 teaches when a fixed workflow beats an agent, then builds both.

1. **9.1 Workflow patterns**
   - Build: ticket triage as a workflow: classify, route, draft a reply, then check the draft.
   - Why: fixed steps are cheaper, testable, and easy to explain to an auditor.
   - Patterns covered: chaining, routing, parallel calls, evaluator-optimizer, orchestrator-workers.
2. **9.2 Agents**
   - Build: a support agent that picks its own tools for multi-step cases, with step and cost budgets, stop conditions and handoff to a person.
   - Bad way → good way: an agent for a job whose steps are known → an agent only when the steps genuinely can’t be known ahead.
3. **9.3 Graph-based agents**
   - Build: the triage flow as a LangGraph4j state graph with checkpoints, so a paused run resumes after an agent approves.
   - Other situations: Spring AI Agent, Spring’s own agent project, began incubating in December 2026. We compare the two and pick by maturity at the time.

Exit check: triage handles the golden tickets correctly, and the agent solves one multi-step case within budget.

## Phase 10: Observability

Phase 10 makes every answer explainable after the fact: what was retrieved, which tools ran, how long it took and what it cost.

1. **10.1 Metrics and tracing**
   - Build: Spring AI observations through Micrometer and OpenTelemetry into Grafana, with one trace spanning the chat call, advisors, vector search and tool calls.
   - Bad way → good way: logging full prompts and responses by default, or using session ids as metric tags → opt-in content capture with redaction, and ids on traces rather than metrics.
2. **10.2 Dashboards, alerts and feedback**
   - Build: latency and error SLOs, cost per tenant, retrieval hit rate, and thumbs up or down stored and fed back into the golden set.

Exit check: given a bad answer a customer reported, you find its trace and explain the cause in under 10 minutes.

## Phase 11: Deployment on AWS, Bedrock and local models

Phase 11 ships DeskMate to AWS and switches it to Bedrock, using the eval suite to prove nothing got worse.

1. **11.1 AWS deployment**
   - Build: a container image on ECS Fargate behind an ALB, RDS PostgreSQL with pgvector, ElastiCache Redis, Secrets Manager, IAM roles instead of keys, and private subnets, all in Terraform.
   - Watch for: ALB idle timeouts cutting long SSE streams, and readiness checks that fail when a model provider is down (they shouldn’t).
2. **11.2 Amazon Bedrock**
   - Build: the Bedrock Converse starter in a `prod` profile, IAM auth, region and model access, and prompt caching, with the full eval suite run before the switch.
   - Other situations: Bedrock’s managed guardrails compared with Spring AI guardrails in code.
3. **11.3 Local and self-hosted models**
   - Build: Ollama for offline development and cheap CI runs. Then when self-hosting pays off (data residency, high steady volume) and what it costs to run.
   - Bad way → good way: assuming a local model matches a hosted one → measuring it on the golden set first.

Exit check: DeskMate runs on AWS with Bedrock and passes the same eval suite it passed in development.

## Finish line

By the end you can build, secure, test, operate and explain a multi-tenant Spring AI application, and show the evidence.

What you can demonstrate:

- Tenant isolation proven by tests across SQL rows, vectors, sessions and caches.
- An eval suite with scores that gates every prompt and model change.
- Prompt-injection and abuse tests, and the defenses that make them pass.
- Traces and cost dashboards that explain any single answer.
- A Terraform-deployed AWS setup running on Bedrock.

Not covered: training or fine-tuning models, frontend work, Kubernetes, and running GPU clusters at scale.

## Sources

- [Spring AI 2.1.0 GA announcement](https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/)
- [Upgrading to Spring AI 2.1](https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html)
- [Spring AI project setup](https://docs.spring.io/spring-ai/reference/getting-started.html)
- [Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/2.1-SNAPSHOT/index.html)
