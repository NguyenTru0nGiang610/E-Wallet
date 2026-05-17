# Mini E-Wallet System

A modular Spring Boot backend for a simulated digital wallet. The service focuses on safe wallet-to-wallet transfers, transactional consistency, decoupled audit logging, and hybrid persistence with MySQL and MongoDB.

The project includes API documentation, automated tests, local database orchestration, code formatting, branch validation, and conventional commit enforcement.

## Features

- Wallet account creation and balance lookup
- Atomic wallet-to-wallet transfers with Spring `@Transactional`
- Pessimistic row locking to protect balances during concurrent transfers
- Financial records stored in MySQL with JPA/Hibernate
- Audit logs stored in MongoDB after the SQL transaction commits
- Spring Events for decoupled side effects
- Regex-based semantic audit code parsing
- Swagger UI with generated OpenAPI documentation
- JUnit 5 tests for core transfer behavior
- Husky hooks for branch naming, commit messages, formatting, and test checks

## Tech Stack

| Area                 | Technology                                           |
| -------------------- | ---------------------------------------------------- |
| Language             | Java 17                                              |
| Framework            | Spring Boot 3                                        |
| API                  | Spring Web, Bean Validation                          |
| SQL persistence      | Spring Data JPA, Hibernate, MySQL                    |
| Document persistence | Spring Data MongoDB, MongoDB                         |
| Documentation        | Springdoc OpenAPI, Swagger UI                        |
| Testing              | JUnit 5, Spring Boot Test, H2                        |
| Local infrastructure | Docker Compose                                       |
| Developer tooling    | Maven, npm, Husky, Commitlint, Prettier, lint-staged |

## Architecture

```text
Client
  |
  v
REST Controllers
  |
  v
Application Services
  |
  +--> MySQL: wallet accounts and transaction records
  |
  +--> Spring Event: TransferCompletedEvent
          |
          v
       MongoDB: audit logs
```

The main transfer flow lives in `TransferService`. It locks both wallet rows, validates the transfer, debits the source wallet, credits the destination wallet, stores a transaction record, and publishes an event. The audit listener runs after commit, so failed SQL transactions do not produce misleading MongoDB audit logs.

## Design Decisions

| Concern             | Approach                                                                            |
| ------------------- | ----------------------------------------------------------------------------------- |
| Balance consistency | Transfers are executed inside a single SQL transaction.                             |
| Concurrent updates  | Wallet rows are locked with pessimistic write locks during balance changes.         |
| Audit durability    | Audit logs are emitted after the SQL transaction commits successfully.              |
| Storage model       | MySQL stores relational financial records; MongoDB stores flexible audit documents. |
| API visibility      | Swagger UI exposes generated OpenAPI documentation for local testing.               |

## Project Structure

```text
.
├── docker-compose.yml
├── pom.xml
├── package.json
├── commitlint.config.cjs
├── scripts/
│   └── validate-branch-name.js
├── src/
│   ├── main/
│   │   ├── java/com/example/ewallet/
│   │   │   ├── account/       # Wallet account domain, repository, service, controller
│   │   │   ├── audit/         # Mongo audit logs, event listener, audit code parser
│   │   │   ├── common/        # Shared API error handling
│   │   │   ├── config/        # OpenAPI, clock, repository store config
│   │   │   └── transaction/   # Transfer domain, service, events, controller
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/example/ewallet/transaction/
└── .husky/
    ├── pre-commit
    ├── commit-msg
    └── pre-push
```

## Requirements

- Java 17 or later
- Maven 3.9 or later
- Docker Desktop or Docker Engine with Docker Compose
- Node.js 20 or later
- npm 10 or later

Check your local versions:

```bash
java -version
mvn -version
docker --version
docker compose version
node -v
npm -v
```

## Installation

Install Java and Maven. On macOS with Homebrew:

```bash
brew install openjdk@17 maven
```

Install Node.js:

```bash
brew install node
```

Install project developer dependencies:

```bash
npm install
```

This installs Husky hooks automatically through the `prepare` script.

## Running Locally

Start MySQL and MongoDB:

```bash
docker compose up -d
```

MySQL is exposed on host port `3307` to avoid conflicts with a local MySQL installation. Inside Docker it still runs on port `3306`.

Run the Spring Boot API:

```bash
mvn spring-boot:run
```

Open Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Stop local infrastructure:

```bash
docker compose down
```

## API Quick Start

Create two wallet accounts:

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H 'Content-Type: application/json' \
  -d '{"ownerName":"Alice","initialBalance":100.00}'

curl -X POST http://localhost:8080/api/accounts \
  -H 'Content-Type: application/json' \
  -d '{"ownerName":"Bob","initialBalance":20.00}'
```

Transfer money:

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H 'Content-Type: application/json' \
  -d '{"fromAccountId":1,"toAccountId":2,"amount":30.00}'
```

Check balances and audit logs:

```bash
curl http://localhost:8080/api/accounts/1
curl http://localhost:8080/api/accounts/2
curl http://localhost:8080/api/audit-logs
```

Parse an audit code:

```bash
curl http://localhost:8080/api/audit-logs/parse/TRX-20260517-FROM1-TO2-ABCDEF12
```

## Testing

Run all tests:

```bash
mvn test
```

Run the full local verification pipeline:

```bash
npm run verify
```

`npm run verify` checks branch naming, validates formatting, and runs the Maven test suite.

## Quality Gates

The repository includes local automation to keep changes consistent before they are shared:

- Branch names are validated against the configured work type prefixes.
- Staged source and documentation files are formatted automatically.
- Commit messages are checked with Conventional Commits.
- Pushes run formatting checks and the Maven test suite.

## Formatting

Format all supported files:

```bash
npm run format
```

Check formatting without writing changes:

```bash
npm run format:check
```

Prettier is configured for Java, XML, YAML, JSON, Markdown, and properties files. Staged files are automatically formatted during `pre-commit` through `lint-staged`.

## Git Automation

This repository uses Husky hooks:

| Hook         | Purpose                                           |
| ------------ | ------------------------------------------------- |
| `pre-commit` | Validate branch name and auto-format staged files |
| `commit-msg` | Validate commit message with Conventional Commits |
| `pre-push`   | Check formatting and run `mvn test`               |

## Branch Naming Rules

Use one of these prefixes:

```text
feat
fix
docs
style
refactor
perf
test
build
ci
chore
revert
```

Valid branch examples:

```text
feat/wallet-transfer
fix/audit-log-after-commit
docs/update-readme
test/transfer-service
```

The validation pattern is:

```text
<type>/<short-description>
<type>-<short-description>
```

## Commit Message Rules

Commit messages follow Conventional Commits:

```text
<type>: <short summary>
```

Valid examples:

```text
feat: add wallet transfer flow
fix: prevent audit logs for rolled back transfers
docs: improve setup guide
test: cover insufficient balance rollback
```

Allowed commit types are the same as the branch prefixes.
