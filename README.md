# PharmaGuard 360

> **Intelligent Pharmacy Risk Management & Compliance Platform**  
> *Final-Year B.Tech Computer Science and Engineering Major Project*

---

## 1. Project Overview

**PharmaGuard 360** is an intelligent pharmacy risk management and regulatory compliance platform engineered to transform retail pharmacy operations from reactive mitigation to proactive risk prevention. 

Unlike traditional pharmacy billing or POS software, PharmaGuard 360 focuses on:
- Batch-level medicine traceability and instant recall containment (**DrugTrace**).
- Prescription-aware compliance and dispensing verification (**RxCheck**).
- Near-expiry financial exposure intelligence and return policy optimization.
- Physical-to-system stock reconciliation (**Inventory Truth Engine**).
- Collaborative stock discovery and secure pharmacy-to-pharmacy transfers.
- AI-assisted invoice and prescription extraction with human-in-the-loop review.
- Operational intelligence queryable via a secure **PharmaGuard AI Copilot**.

---

## 2. Technology Stack

### Backend
- **Language:** Java 17 LTS
- **Framework:** Spring Boot 3.4.x (Spring Web, Spring Data JPA, Spring Security 6)
- **Database:** PostgreSQL (with dual-profile support for in-memory H2 development/testing)
- **Database Migrations:** Flyway
- **API Documentation:** OpenAPI 3 / Swagger UI (`springdoc-openapi`)
- **Build System:** Maven 3.9+ / Maven Wrapper

### Frontend (Planned)
- **Framework:** React.js + Vite
- **Styling:** Tailwind CSS + Lucide Icons
- **State & HTTP:** Axios, Context API / TanStack Query
- **Visualizations:** Recharts

### AI & Services (Planned)
- **LLM:** Google Gemini API (Structured Document Extraction & Natural Language Copilot)
- **Document Processing:** Apache PDFBox & OCR

---

## 3. Project Structure

```text
PharmaGuard/
│
├── backend/                       # Spring Boot 3.x modular monolithic backend
│   ├── src/main/java/             # Domain-driven backend modules
│   ├── src/main/resources/        # Configurations and Flyway SQL migrations
│   └── pom.xml                    # Maven dependencies and build plugins
│
├── frontend/                      # React.js application
│
├── documentation/                 # Technical project documentation
│   ├── requirements/              # Functional & non-functional requirements
│   ├── database/                  # ER diagrams and schema specifications
│   ├── api/                       # OpenAPI specifications and Postman collections
│   └── diagrams/                  # System architecture, UML, and sequence diagrams
│
├── PROJECT_EXECUTION_ROADMAP_AND_SUMMARY.md # Master 8-Part roadmap and execution ledger
├── README.md                      # Project overview
└── .gitignore                     # Git ignore rules
```

---

## 4. 8-Part Development Roadmap

PharmaGuard 360 is engineered systematically across 8 distinct phases:

1. **Part 1:** Architectural Foundation, Maven/Spring Boot 3 Baseline, Core Common Infrastructure, Exception Handling, Auditing, Profiles, OpenAPI/Swagger & Health Verification. *(Executed)*
2. **Part 2:** Multi-Tenant Pharmacy Management, User Directory & Spring Security 6 with JWT and RBAC.
3. **Part 3:** Master Medicine Catalogue, Regulatory Status Registry & Identity Resolution Engine (Fuzzy Matching & Deduplication).
4. **Part 4:** Smart Inventory Management, Batch-Level Traceability, Supplier Management & Immutable Stock Movement Ledger.
5. **Part 5:** DrugTrace (Medicine Recall & Hard Backend Sales Blocking) & RxCheck (Prescription Compliance & H1 Register).
6. **Part 6:** Inventory Truth Engine (Reconciliation & Discrepancies), Expiry/Financial Risk Intelligence & Demand/Reorder Analytics.
7. **Part 7:** Multi-Pharmacy Collaborative Network (Stock Transfer Workflow), Storage Temperature Monitoring & Gemini AI Operational Copilot.
8. **Part 8:** React Frontend UI, End-to-End System Integration, Security/Concurrency Testing & Final Viva/Project Documentation.

For complete execution records, architectural decisions, and testing guides, see:
[`PROJECT_EXECUTION_ROADMAP_AND_SUMMARY.md`](./PROJECT_EXECUTION_ROADMAP_AND_SUMMARY.md)

---

## 5. Quick Start (Backend)

### Prerequisites
- **Java 17 JDK** (`java -version`)
- **Maven 3.9+** or use the included Maven wrapper (`./mvnw`)

### Running the Application

```bash
# Navigate to backend
cd backend

# Run with Development Profile (H2 in-memory mode, zero DB setup required for immediate run)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or package and execute
mvn clean package
java -jar target/pharmaguard-backend-1.0.0.jar --spring.profiles.active=dev
```

### Interactive API Documentation (Swagger)
Once started, visit:
- **Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI JSON:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Health Check:** [http://localhost:8080/api/v1/health](http://localhost:8080/api/v1/health)
- **System Status:** [http://localhost:8080/api/v1/system/status](http://localhost:8080/api/v1/system/status)
