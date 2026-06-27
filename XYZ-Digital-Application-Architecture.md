# Application Architecture Document

## Project
- Client: XYZ Digital
- Domain: E-commerce (online + physical stores in Delhi and Bengaluru)
- Date: 2026-06-27
- Version: Draft v1.0

## 1. Executive Summary
This document reviews the proposed technology decisions and defines the target application architecture for XYZ Digital's e-commerce platform.

Approved stack direction from architecture team:
1. Frontend: Angular SPA
2. Backend: Spring Boot 4.0 with Java 17
3. Data: MySQL for relational data + MongoDB for non-relational data

The overall direction is viable for scale and enterprise operations, with one major compatibility risk that should be resolved before implementation.

## 2. Architecture Decision Review

### 2.1 Frontend: Angular SPA
Decision status: Conditionally approved

Strengths:
1. Strong structure for large teams and long-term maintainability.
2. Mature tooling, testing support, and enterprise patterns.
3. Good fit for admin and operations modules with complex forms and role-based workflows.

Risks:
1. Pure SPA can reduce SEO effectiveness for e-commerce product pages.
2. First-load performance can suffer if bundle size is not controlled.

Recommendations:
1. Use Angular with SSR/prerender for SEO-critical routes:
   - Home
   - Category pages
   - Product detail pages
2. Keep admin/store console as SPA-only (SEO not required).
3. Enforce performance budgets in CI for JS/CSS bundles.

### 2.2 Backend: Spring Boot 4.0 with Java 17
Decision status: Not approved as stated (compatibility risk)

Findings:
1. Spring Boot 4.0 baseline is expected to require newer Java versions than 17.
2. Pairing Boot 4.0 with Java 17 may be unsupported or short-lived depending on final Boot 4 GA requirements.

Risk:
1. Build/runtime incompatibility and dependency dead-ends.
2. Security patching and ecosystem support uncertainty.

Recommendations (choose one path and lock it):
1. Path A (preferred for long-term): Spring Boot 4.x + Java 21 LTS.
2. Path B (if Java 17 is mandatory): Spring Boot 3.x LTS + Java 17.

Architecture note:
1. All service contracts and modules below remain valid for either path.
2. Only runtime baseline and dependency BOM change.

### 2.3 Database: MySQL + MongoDB
Decision status: Approved with governance constraints

Strengths:
1. MySQL is strong for ACID transactional workloads (orders, payments, inventory).
2. MongoDB is suitable for flexible schemas (catalog attributes, denormalized read models, activity/events).
3. Enables polyglot persistence aligned to domain needs.

Risks:
1. Cross-database transactional consistency complexity.
2. Operational overhead (backup, observability, index tuning across two data stores).
3. Team skill variance may slow delivery.

Recommendations:
1. Keep order/payment/inventory authoritative in MySQL only.
2. Use MongoDB for non-transactional and schema-flexible domains:
   - Product content projections
   - Search documents
   - Session/activity or recommendation events
3. Do not implement cross-DB distributed transactions.
4. Use outbox/event-driven synchronization from MySQL to MongoDB read models.

## 3. Target Architecture

### 3.1 Architecture Style
1. Modular monolith for MVP with strict domain modules.
2. Event-driven integration internally using asynchronous messaging.
3. Evolution path to microservices after scale/throughput triggers.

### 3.2 High-Level Components
1. Customer Web Application (Angular SSR/prerender + SPA hydration)
2. Admin and Store Operations Web Application (Angular SPA)
3. API Gateway/BFF
4. Core domain modules/services:
   - Identity and Access
   - Catalog
   - Cart
   - Checkout
   - Orders
   - Payments
   - Inventory
   - Fulfillment and BOPIS
   - Returns and Refunds
   - Promotions
   - Notifications
   - Reporting
5. Async processing layer:
   - Event bus/queue
   - Worker processors
6. Data layer:
   - MySQL (system of record)
   - MongoDB (document/read models)
   - Redis cache
7. Integration adapters:
   - Payment gateway
   - Logistics provider
   - SMS/Email/WhatsApp
   - Optional POS/ERP connectors

## 4. Runtime Architecture

### 4.1 Frontend Runtime
1. Angular application served through CDN and edge cache.
2. SSR/prerender service for SEO pages.
3. Browser-side hydration for interactive features.

### 4.2 Backend Runtime
1. Spring Boot application runtime (containerized).
2. Stateless API instances behind load balancer.
3. Worker processes for async jobs:
   - Payment reconciliation
   - Notification dispatch
   - Inventory sync/reconciliation
   - Search/read model updates

### 4.3 Runtime Quality Controls
1. Idempotency keys for checkout and payment callbacks.
2. Retry with exponential backoff for external APIs.
3. Circuit breaker and timeout policies on integrations.
4. Correlation ID propagation for tracing.

## 5. Deployment Architecture

### 5.1 Environments
1. Local: developer machines with dockerized dependencies.
2. DEV: shared integration environment.
3. QA/UAT: test and business validation environment.
4. PRE-PROD: production-like environment for performance/security checks.
5. PROD: high-availability live environment.

### 5.2 Topology
1. Edge: DNS, CDN, WAF, TLS termination.
2. App tier: container platform (Kubernetes or managed container service).
3. Data tier: managed MySQL, managed MongoDB, managed Redis.
4. Messaging tier: managed queue/event platform.
5. Observability tier: logs, metrics, traces, alerting.

### 5.3 CI/CD
1. Pull request gates: lint, unit tests, integration tests, SAST, dependency scan.
2. Build immutable artifacts and signed container images.
3. Progressive deployment strategy:
   - Canary or blue-green for production.
4. Automated rollback on SLO degradation.

## 6. Data Architecture

### 6.1 Data Ownership Model
MySQL authoritative domains:
1. users, roles, addresses
2. carts, orders, order_items
3. payments, refunds
4. inventory by location
5. shipments and returns
6. promotions and redemptions
7. audit trails

MongoDB domains:
1. product content documents (rich attributes/specification variants)
2. denormalized catalog query/read models
3. customer behavior events (optional)
4. recommendation and merchandising documents (future)

### 6.2 Consistency and Synchronization
1. Use transactional outbox in MySQL.
2. Publish domain events to queue/event bus.
3. Consumers build/update MongoDB read models asynchronously.
4. Accept eventual consistency for catalog/search views.
5. Keep checkout/inventory/payment flows strongly consistent in MySQL.

### 6.3 Data Governance
1. PII encryption at rest and in transit.
2. Field-level masking in logs.
3. Backup and restore strategy for both MySQL and MongoDB.
4. Retention policy by domain and legal requirements.

## 7. Security Architecture
1. OAuth2/OIDC based authentication and JWT access tokens.
2. RBAC for admin and store managers (city/location scoped permissions).
3. MFA mandatory for admin users.
4. Secrets in vault; no secrets in source code.
5. WAF rules, rate limiting, bot and abuse controls.
6. OWASP ASVS-aligned secure development practices.

## 8. Non-Functional Targets
1. Availability: 99.9% monthly uptime target.
2. Performance:
   - API P95 <= 500 ms for core endpoints.
   - Search P95 <= 700 ms under normal load.
3. Scalability:
   - Horizontal scaling for API and worker tiers.
4. DR:
   - RPO <= 15 minutes
   - RTO <= 2 hours

## 9. Key Risks and Mitigations
1. Risk: Spring Boot 4.0 with Java 17 incompatibility.
   - Mitigation: finalize baseline as either Boot 4 + Java 21 or Boot 3.x + Java 17 before development starts.
2. Risk: SEO loss with SPA-only storefront.
   - Mitigation: SSR/prerender for public catalog/product pages.
3. Risk: Dual database complexity.
   - Mitigation: clear data ownership + outbox/event synchronization + operational runbooks.
4. Risk: Inventory mismatch across online and stores.
   - Mitigation: reservation model, reconciliation workers, branch-level audit trails.

## 10. Final Recommendations
1. Keep Angular as approved frontend framework.
2. Resolve backend runtime baseline immediately:
   - Preferred: Spring Boot 4.x with Java 21 LTS.
   - Alternate: Spring Boot 3.x with Java 17.
3. Proceed with MySQL + MongoDB under strict domain ownership and event-driven sync.
4. Start MVP as modular monolith and define extraction triggers for future microservices.

## 11. Implementation Readiness Checklist
1. Confirm Java and Spring Boot compatibility matrix.
2. Define MySQL vs MongoDB domain ownership document.
3. Finalize SSR scope and SEO routes.
4. Finalize cloud and managed service choices.
5. Define SLOs and observability dashboards before UAT.
6. Prepare threat model and security test plan.
