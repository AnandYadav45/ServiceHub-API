# ServiceHub — Application Architecture & Technical Overview

## 1. Overview

**ServiceHub** is a service marketplace and commerce platform for laptop/desktop repair services, laptop/product sales, vendor management, and AMC subscriptions.

The application uses a modular Spring Boot microservice-style architecture. Business domains are separated while common technical infrastructure such as JWT handling, correlation IDs, logging, error handling, auditing, REST communication, and caching is shared.

### Core capabilities

- Customer authentication and identity management
- Laptop/desktop repair service requests
- Lead and vendor management
- Category and subcategory management
- Product catalogue and product images
- Orders and order items
- AMC plans and subscriptions
- Administration APIs
- Central API Gateway
- Shared security, logging, error handling, and technical infrastructure

---

## 2. High-Level Architecture

```text
                         ┌──────────────────────┐
                         │       CLIENT         │
                         │ Web / Mobile / Admin │
                         └──────────┬───────────┘
                                    │
                                    ▼
                    ┌──────────────────────────────┐
                    │       API GATEWAY :8080      │
                    │                              │
                    │ CORS                         │
                    │ Correlation ID               │
                    │ Request Logging               │
                    │ Rate Limiting                 │
                    │ JWT validation                │
                    │ Secure Headers                │
                    │ Routing                       │
                    └───────┬──────┬──────┬────────┘
                            │      │      │
             ┌──────────────┘      │      └──────────────┐
             ▼                     ▼                     ▼
    ┌────────────────┐    ┌────────────────┐    ┌────────────────┐
    │ AUTH :8081     │    │ CRM :8082      │    │ COMMERCE :8083 │
    │                │    │                │    │                │
    │ Login          │    │ Customer       │    │ Products       │
    │ Registration   │    │ Address        │    │ Orders         │
    │ OTP            │    │ Category       │    │ Order Items    │
    │ JWT            │    │ SubCategory    │    │ Product Image  │
    │ Refresh Token  │    │ Vendor         │    │                │
    │ Users          │    │ Lead           │    │                │
    └────────────────┘    │ ServiceRequest │    └────────────────┘
                          │ Assignment     │
                          └───────┬────────┘
                                  │
                          ┌───────▼────────┐
                          │ AMC :8084       │
                          │                │
                          │ AMC Plans      │
                          │ Subscription   │
                          └────────────────┘

              ┌──────────────────────────────────────┐
              │          COMMON / COMMON-CORE        │
              │                                      │
              │ JWT • Security • Error handling      │
              │ Correlation ID • Logging              │
              │ RestClient • Cache • Auditing         │
              │ Shared technical primitives           │
              └──────────────────────────────────────┘

              ┌──────────────────────────────────────┐
              │             PostgreSQL               │
              │          servicehub_db /             │
              │             servicehub               │
              └──────────────────────────────────────┘
```

---

## 3. Project Modules

| Module | Port | Responsibility |
|---|---:|---|
| `servicehub-api-gateway` | 8080 | Central entry point, routing, gateway security, rate limiting, CORS, correlation ID, request logging |
| `servicehub-auth` | 8081 | Authentication, users, JWT, refresh tokens, OTP-related authentication |
| `servicehub-crm` | 8082 | Customers, addresses, leads, service requests, vendors, categories and assignments |
| `servicehub-commerce` | 8083 | Products, product images, orders and order items |
| `servicehub-amc` | 8084 | AMC plans and AMC subscriptions |
| `servicehub-common` | — | Shared Spring infrastructure |
| `servicehub-common-core` | — | Shared framework-light technical primitives |
| `servicehub-parent` | — | Maven parent and dependency/version management |

---

## 4. Technology Stack

| Technology | Usage |
|---|---|
| Java 21 | Application runtime |
| Spring Boot 4.1.0 | Application framework |
| Spring Framework 7 | Core framework |
| Spring Cloud 2025.1.2 | Gateway/microservice infrastructure |
| Spring Cloud Gateway | API Gateway |
| Spring Security | Authentication and authorization |
| JJWT 0.13.0 | JWT creation/validation |
| PostgreSQL 16.1 | Database |
| Hibernate / Spring Data JPA | ORM and persistence |
| Flyway | Database migrations |
| HikariCP | Database connection pooling |
| MapStruct 1.6.3 | DTO/entity mapping |
| Caffeine | Local application cache |
| Lombok | Boilerplate reduction |
| Maven | Build and dependency management |

---

## 5. Request Flow

Every external API request enters through the API Gateway.

```text
Client
   │
   ▼
API Gateway :8080
   │
   ├── CORS
   ├── Correlation ID
   ├── Request Logging
   ├── Rate Limiting
   ├── JWT validation
   ├── Secure Headers
   └── Route selection
          │
          ▼
       Service
          │
          ├── Service-level security
          ├── Controller
          ├── Service Layer
          ├── Repository
          ▼
       PostgreSQL
```

The Gateway handles traffic management and routing. Business logic remains inside individual services.

---

## 6. API Gateway

The API Gateway is the public entry point of ServiceHub.

### Responsibilities

- Central request entry point
- Route requests to the correct service
- CORS
- JWT validation at the system boundary
- Rate limiting
- Correlation ID generation/propagation
- Request logging
- Secure HTTP headers
- Gateway-level error handling

### Current routing

```text
/api/v1/auth/**                    → Auth :8081

/api/v1/leads/**                   → CRM :8082
/api/v1/admin/vendors/**           → CRM :8082
/api/v1/admin/categories/**        → CRM :8082
/api/v1/admin/subcategories/**     → CRM :8082

/api/v1/orders/**                  → Commerce :8083
/api/v1/admin/products/**          → Commerce :8083
/uploads/**                        → Commerce :8083

/api/v1/amc-subscriptions/**       → AMC :8084
/api/v1/admin/amc-plans/**         → AMC :8084
```

Clients should normally communicate through port `8080` rather than directly calling internal service ports.

---

## 7. Authentication Flow

Authentication is owned by the Auth service.

```text
Client
  │
  ▼
Gateway :8080
  │
  ▼
Auth :8081
  │
  ├── Validate credentials / OTP
  ├── Load user
  ├── Authenticate
  ├── Generate JWT
  └── Generate refresh token
  │
  ▼
Client
```

Example JWT payload:

```json
{
  "sub": "123",
  "role": "CUSTOMER",
  "iat": "...",
  "exp": "..."
}
```

For the current HS256 design, services that validate JWTs must use the same signing secret.

---

## 8. JWT Request Flow

For an authenticated request:

```text
Client
  │
  │ Authorization: Bearer <JWT>
  ▼
Gateway
  │
  ├── Extract JWT
  ├── Validate JWT
  ├── Extract userId
  └── Extract role
  │
  ▼
Target Service
  │
  ├── Validate/authenticate request
  ├── Apply authorization rules
  │
  ▼
Controller
```

Gateway-level JWT validation protects the system boundary. Service-level security remains responsible for the service's own authorization policy.

---

## 9. Correlation ID

A correlation ID traces a request across services.

```text
Client
  │
  │ X-Correlation-ID: ABC-123
  ▼
Gateway
  │
  │ ABC-123
  ▼
Commerce
  │
  │ ABC-123
  ▼
CRM
```

Example logs:

```text
ABC-123  Gateway   → POST /api/v1/orders
ABC-123  Commerce  → Creating order
ABC-123  Commerce  → Calling CRM
ABC-123  CRM       → Customer lookup
ABC-123  CRM       → Customer found
ABC-123  Commerce  → Order created
```

---

## 10. Common-Core

`servicehub-common-core` contains shared, framework-light technical primitives.

```text
Common-Core
   │
   ├── JWT primitives
   ├── JwtTokenProvider
   ├── AuthenticatedUser
   ├── ErrorResponse
   ├── Shared constants
   └── Technical utility classes
```

The module should remain relatively independent from servlet-specific application infrastructure.

---

## 11. Common

`servicehub-common` provides reusable Spring infrastructure.

```text
Common
   │
   ├── JWT authentication infrastructure
   ├── JwtAuthenticationFilter
   ├── AuthenticationEntryPoint
   ├── AccessDeniedHandler
   ├── CorrelationIdFilter
   ├── RequestLoggingFilter
   ├── LoggingInterceptor
   ├── Exception handling
   ├── RestClient configuration
   ├── Caffeine cache
   ├── JPA auditing
   └── Spring auto-configuration
```

The objective is to avoid duplicating technical infrastructure across services.

---

## 12. CRM Service

CRM is responsible for the service marketplace and operational domain.

### Main domain model

```text
Customer
   │
   ├── Address
   │
   └── ServiceRequest
           │
           ▼
      LeadAssignment
           │
           ▼
         Vendor
```

Additional administrative entities:

```text
Category
   │
   ▼
SubCategory

Vendor
   │
   ▼
VendorCommissionRate
```

### Responsibilities

- Customer-related service operations
- Address management
- Lead management
- Service requests
- Vendor management
- Vendor assignment
- Categories
- Subcategories
- Vendor commission configuration

---

## 13. Service Request Flow

A customer requesting laptop repair follows:

```text
Customer
   │
   ▼
Select service
   │
   ▼
Category
   │
   ▼
SubCategory
   │
   ▼
Create service request / lead
   │
   ▼
CRM
   │
   ▼
Vendor assignment
   │
   ▼
Vendor
   │
   ▼
Service completed
```

CRM owns this operational lifecycle.

---

## 14. Vendor Flow

Administrative vendor management is handled by CRM.

```text
Admin
  │
  ▼
Gateway
  │
  ▼
CRM
  │
  ├── Create vendor
  ├── Update vendor
  ├── Configure vendor
  ├── Configure categories
  └── Configure commission
```

Service fulfillment:

```text
Customer Request
       │
       ▼
CRM
       │
       ▼
Lead Assignment
       │
       ▼
Vendor
```

---

## 15. Commerce Service

Commerce owns the product-selling domain.

### Main entities

```text
Product
   │
   └── ProductImage

Order
   │
   └── OrderItem
```

### Responsibilities

- Product catalogue
- Product administration
- Product images
- Orders
- Order items
- Order lifecycle

---

## 16. Product Flow

```text
Admin
  │
  ▼
Gateway
  │
  ▼
Commerce
  │
  ├── Create product
  ├── Update product
  ├── Upload product image
  └── Manage product information
```

Customers access the catalogue through Commerce:

```text
Customer
   │
   ▼
Gateway
   │
   ▼
Commerce
   │
   ▼
Product Catalogue
```

---

## 17. Order Flow

```text
Customer
   │
   ▼
Browse products
   │
   ▼
Select product
   │
   ▼
Create order
   │
   ▼
Commerce
   │
   ├── Validate product
   ├── Validate availability
   ├── Calculate order
   ├── Create Order
   └── Create OrderItems
```

Example order lifecycle:

```text
CREATED
   ↓
CONFIRMED
   ↓
PROCESSING
   ↓
SHIPPED
   ↓
DELIVERED
```

The exact state model belongs to Commerce.

---

## 18. AMC Service

AMC owns the Annual Maintenance Contract domain.

### Main entities

```text
AmcPlan
   │
   ▼
AmcSubscription
```

### Plan flow

```text
Admin
  │
  ▼
AMC
  │
  ▼
Create / manage AMC Plan
```

### Customer subscription flow

```text
Customer
   │
   ▼
View AMC Plans
   │
   ▼
Select Plan
   │
   ▼
Create Subscription
   │
   ▼
AMC Subscription
   │
   ▼
Active
```

---

## 19. Business Domain Relationship

```text
                         CUSTOMER
                            │
             ┌──────────────┼──────────────┐
             │              │              │
             ▼              ▼              ▼
          SERVICE        COMMERCE         AMC
             │              │              │
             ▼              ▼              ▼
           LEAD           ORDER           PLAN
             │              │              │
             ▼              ▼              ▼
          VENDOR        ORDER ITEMS    SUBSCRIPTION
             │
             ▼
       SERVICE COMPLETED
```

The domains remain separated. CRM should not directly manipulate Commerce tables, and Commerce should not directly manipulate CRM tables.

---

## 20. Inter-Service Communication

When one service needs information owned by another service, it communicates through an API.

### Correct

```text
Commerce
   │
   │ REST call
   ▼
CRM API
   │
   ▼
CRM
   │
   ▼
CRM Database
```

### Avoid

```text
Commerce
   │
   └──────────► CRM database tables
                         ❌
```

---

## 21. Database Architecture

The current learning setup uses PostgreSQL.

```text
PostgreSQL
    │
    ▼
servicehub_db
    │
    ▼
servicehub schema
    │
    ├── Auth
    │     ├── users
    │     ├── refresh_tokens
    │     └── login_attempts
    │
    ├── CRM
    │     ├── category
    │     ├── sub_category
    │     ├── address
    │     ├── vendor
    │     ├── vendor_commission_rate
    │     ├── service_request
    │     └── lead_assignment
    │
    ├── Commerce
    │     ├── products
    │     ├── product_images
    │     ├── orders
    │     └── order_items
    │
    └── AMC
          ├── amc_plan
          └── amc_subcriptions
```

The current shared database/schema is a practical choice for the learning project. Logical table ownership remains service-specific.

---

## 22. Database Startup Lifecycle

```text
Spring Boot
   │
   ▼
Datasource
   │
   ▼
HikariCP
   │
   ▼
PostgreSQL
   │
   ▼
Flyway migrations
   │
   ▼
Hibernate metadata
   │
   ▼
ddl-auto = validate
   │
   ▼
EntityManagerFactory
   │
   ▼
Application ready
```

Flyway owns database schema changes. Hibernate validates the schema rather than automatically modifying it.

Recommended setting:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```

---

## 23. Persistence Architecture

The normal service structure is:

```text
Controller
    │
    ▼
Service
    │
    ▼
Repository
    │
    ▼
Entity
    │
    ▼
PostgreSQL
```

DTOs are used at API boundaries, and MapStruct is used for DTO/entity mapping where appropriate.

---

## 24. Error Handling

A consistent error structure is used across the application.

Example:

```json
{
  "code": "SECURITY-401-003",
  "message": "Authentication required",
  "errors": null,
  "path": "/api/v1/orders",
  "traceId": "ABC-123"
}
```

Typical security errors:

```text
401
SECURITY-401-003
Authentication required
```

```text
403
SECURITY-403-001
Access denied
```

Internal exception details and sensitive information should not be exposed to API clients.

---

## 25. Security Architecture

Security is distributed across two levels.

### Gateway security

```text
Client
  ↓
Gateway
  ├── CORS
  ├── JWT validation
  ├── Rate limiting
  └── Secure headers
```

### Service security

```text
Service
  ├── JWT authentication
  ├── Authorization
  ├── Role checks
  └── Business-level access control
```

---

## 26. Caching

The current architecture uses Caffeine for local in-memory caching.

```text
Service
   │
   ▼
Caffeine Cache
   │
   ├── Cache hit → return value
   │
   └── Cache miss
            │
            ▼
         Database
            │
            ▼
         Cache value
```

Redis is intentionally not required at this stage.

---

## 27. REST Client Communication

For synchronous service-to-service communication:

```text
Service A
   │
   ▼
RestClient
   │
   ├── Authorization context where appropriate
   ├── Correlation ID
   ├── Connect timeout
   └── Read timeout
   │
   ▼
Service B
```

Correlation IDs should be propagated across service calls. Authorization headers should only be forwarded when the target service actually needs the authenticated context.

---

## 28. Auditing

Common provides shared JPA auditing infrastructure.

```text
Application operation
       │
       ▼
Entity change
       │
       ▼
JPA auditing
       │
       ▼
createdBy / createdAt
updatedBy / updatedAt
```

Business audit events can additionally be recorded where required.

---

## 29. Logging Architecture

Logging configuration remains service/deployment-specific.

Common provides reusable infrastructure such as:

- `CorrelationIdFilter`
- `RequestLoggingFilter`
- `LoggingInterceptor`

Sensitive information should not be logged:

- Passwords
- OTPs
- JWTs
- Authorization headers
- Cookies
- Sensitive request/response payloads

---

## 30. Configuration Management

Configuration is environment-specific.

```text
application.yml
application-dev.yml
application-prod.yml
```

Typical configuration includes:

- Database URL
- Database credentials
- JWT secret
- Service ports
- Logging settings
- Timeouts
- Cache configuration
- Feature flags

Secrets should ultimately be supplied through secure environment configuration rather than committed to source control.

---

## 31. Architecture Principles

### Single public entry point

```text
Client → Gateway
```

### Business ownership by service

```text
Auth     → Identity
CRM      → Service marketplace
Commerce → Products/orders
AMC      → AMC
```

### No direct database access between services

```text
Service → API → Service
```

### Shared technical infrastructure

```text
Common / Common-Core
```

### Stateless API security

JWT-based authentication is used instead of server-side HTTP sessions.

### Explicit database migrations

Flyway owns schema changes.

### Hibernate schema validation

```text
ddl-auto = validate
```

### Distributed request traceability

Correlation IDs are propagated across service boundaries.

### Avoid unnecessary infrastructure

The current project intentionally does not require:

- Kafka
- Redis
- Eureka
- Consul
- Kubernetes
- Paid monitoring platforms

These can be introduced later when actual requirements justify them.

---

## 32. End-to-End Example — Laptop Repair

```text
Customer
   │
   │ Login
   ▼
Gateway
   │
   ▼
Auth
   │
   ├── Validate credentials
   └── Issue JWT
   │
   ▼
Customer receives JWT
   │
   │ POST /api/v1/leads
   ▼
Gateway
   │
   ├── Correlation ID
   ├── JWT validation
   ├── Rate limit
   └── Routing
   │
   ▼
CRM
   │
   ├── Authenticate request
   ├── Validate customer
   ├── Validate address
   ├── Validate category/subcategory
   ├── Create service request
   └── Create lead
   │
   ▼
Lead Assignment
   │
   ▼
Vendor
   │
   ▼
Repair service
   │
   ▼
Service completed
```

---

## 33. End-to-End Example — Laptop Purchase

```text
Customer
   │
   ▼
Gateway
   │
   ▼
Commerce
   │
   ├── Browse products
   ├── Select product
   └── Create order
           │
           ├── Validate product
           ├── Create Order
           └── Create OrderItems
                   │
                   ▼
               PostgreSQL
```

Payment capability can be integrated later without coupling Commerce directly to payment implementation details.

---

## 34. End-to-End Example — AMC Subscription

```text
Customer
   │
   ▼
Gateway
   │
   ▼
AMC
   │
   ├── Fetch available plans
   ├── Select plan
   └── Create subscription
           │
           ▼
       PostgreSQL
           │
           ▼
    Active AMC Subscription
```

---

## 35. Final Architecture

```text
                              ┌───────────────┐
                              │    CLIENT     │
                              └───────┬───────┘
                                      │
                                      ▼
                         ┌────────────────────────┐
                         │ API GATEWAY :8080      │
                         │                        │
                         │ Routing                │
                         │ JWT                   │
                         │ CORS                  │
                         │ Rate Limit            │
                         │ Correlation ID         │
                         │ Logging                │
                         │ Secure Headers         │
                         └───────┬────────────────┘
                                 │
             ┌───────────────────┼───────────────────┐
             │                   │                   │
             ▼                   ▼                   ▼
      ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
      │ AUTH :8081  │     │ CRM :8082   │     │ COMMERCE    │
      │             │     │             │     │ :8083       │
      │ Identity    │     │ Customers   │     │ Products    │
      │ Users       │     │ Leads       │     │ Orders      │
      │ JWT         │     │ Vendors     │     │ Images      │
      │ Refresh     │     │ Services    │     └─────────────┘
      └─────────────┘     └──────┬──────┘
                                  │
                                  ▼
                           ┌─────────────┐
                           │ AMC :8084   │
                           │             │
                           │ Plans       │
                           │ Subscription│
                           └─────────────┘


             ┌──────────────────────────────────────────┐
             │          COMMON / COMMON-CORE           │
             │                                          │
             │ Security │ JWT │ Errors │ Logging       │
             │ Correlation │ REST │ Cache │ Auditing   │
             └────────────────────┬─────────────────────┘
                                  │
                                  ▼
                     ┌──────────────────────────┐
                     │       PostgreSQL         │
                     │                          │
                     │ servicehub_db            │
                     │ servicehub schema        │
                     └──────────────────────────┘
```

---

## 36. Project Goal

The goal of ServiceHub is to provide a practical microservice architecture for a laptop/desktop service and commerce platform while keeping the system understandable and maintainable.

The architecture separates:

```text
Infrastructure
     ↓
Common / Common-Core

Traffic Management
     ↓
API Gateway

Identity
     ↓
Auth

Service Marketplace
     ↓
CRM

Product Commerce
     ↓
Commerce

Maintenance Contracts
     ↓
AMC
```

This separation allows each business capability to evolve independently while maintaining a consistent security, logging, error-handling, and communication model across the platform.
