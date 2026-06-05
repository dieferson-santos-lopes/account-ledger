# account-ledger

API REST em **Spring Boot 3 + Java 21** com **PostgreSQL via Docker**.
Implementa a **rotina de transações**: cada cliente (cardholder) tem uma conta; cada operação gera uma transação associada à conta, com um tipo de operação específico.

Arquitetura em camadas `application` / `domain` / `infra`, um use case por classe (`execute`), DTOs como `record`, testes com JUnit 5 + Mockito + Testcontainers.

## Domínio

| Tabela | Campos | Observações |
|---|---|---|
| `account` | `id`, `document_number`, `active`, `created_at`, `updated_at` | Conta do cliente; `document_number` é único (constraint `UNIQUE` no banco). A entidade mapeia só `id` e `document_number` — as demais colunas ficam reservadas para auditoria futura |
| `transaction` | `id`, `account_id` (FK), `operation_type`, `amount`, `event_date`, `updated_at` | `operation_type` guarda o **nome do enum** (`VARCHAR`); `event_date` é preenchido pelo **banco** (`DEFAULT now()`) no insert e relido via `@Generated` |

Os tipos de operação **não são tabela** — vivem no enum `OperationType` (código + direção): 1=Normal Purchase, 2=Purchase with installments, 3=Withdrawal, 4=Credit Voucher.

**Regra de sinal do `amount`**: o cliente sempre envia um valor **positivo** (`@Positive` no request); o domínio aplica o sinal conforme o tipo de operação — compra, parcelado e saque ficam **negativos**; voucher de crédito fica **positivo**. A regra é intrínseca ao tipo: cada constante do enum declara sua direção e `OperationType.signed(amount)` aplica o sinal.

---

## Pré-requisitos

- **JDK 21** (`java -version`)
- **Maven 3.9+** (`mvn -version`)
- **Docker** + **Docker Compose** — plugin v2 (`docker compose version`) **ou** standalone (`docker-compose version`); o Makefile detecta automaticamente qual está disponível
  - Para forçar um comando específico: `make up COMPOSE=docker-compose`

---

## Estrutura do projeto

```
account-ledger/
├── docker-compose.yml          → Postgres 16 (porta 5432)
├── Makefile                    → atalhos (up/down/run/test/...)
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/pismo/accountledger/
    │   │   ├── AccountLedgerApplication.java
    │   │   ├── application/
    │   │   │   └── controllers/       → AccountController (POST/GET), TransactionController (POST)
    │   │   ├── domain/
    │   │   │   ├── exceptions/        → ResourceNotFound, ResourceAlreadyExists, InvalidOperation
    │   │   │   ├── account/           → entities / models / usecases (Create, Find)
    │   │   │   └── transaction/       → entities (Transaction, OperationType) / models / usecase (Create)
    │   │   └── infra/
    │   │       ├── account/repositories/      → AccountRepository
    │   │       ├── transaction/repositories/  → TransactionRepository
    │   │       └── handlers/          → GlobalExceptionHandler (@RestControllerAdvice) + ApiError
    │   └── resources/
    │       ├── application.yaml       → JSON em snake_case, Flyway, datasource
    │       ├── application-local.yaml
    │       └── db/migration/
    │           ├── V1__create_account_table.sql
    │           └── V2__create_transaction_table.sql
    └── test/
        ├── java/com/pismo/accountledger/
        │   ├── application/controllers/        → AccountControllerTest, TransactionControllerTest (unit, Mockito)
        │   ├── domain/transaction/entities/    → OperationTypeTest (regra de sinal + fromCode)
        │   ├── domain/transaction/usecases/    → CreateTransactionUseCaseTest (orquestração + erros)
        │   ├── integration/                    → ContextTestMockDatabase + Account/Transaction integration
        │   └── helper/                         → AccountTestHelper, TransactionTestHelper
        └── resources/
            ├── application-test.yaml
            ├── json/account-request.json, transaction-request.json
            └── scripts_sql/clean-database.sql, load-account.sql
```

---

## Como rodar

### 1. Subir o banco

```bash
make up
```

Sobe o container `account-ledger-postgres` e aguarda o healthcheck. Conexão:

| Parâmetro | Valor |
|---|---|
| Host | `localhost` |
| Porta | `5432` |
| Database | `account_ledger` |
| Usuário | `account_ledger` |
| Senha | `account_ledger` |
| JDBC URL | `jdbc:postgresql://localhost:5432/account_ledger` |

```bash
# psql dentro do container
make psql

# ou da sua máquina (precisa do psql instalado)
psql -h localhost -p 5432 -U account_ledger -d account_ledger
```

> ⚠️ O banco sobe **vazio** — as tabelas são criadas pelo Flyway, que roda de duas formas:
> - automaticamente no startup da aplicação (`make run`); ou
> - manualmente com `make migration` (útil para inspecionar/debugar o schema sem subir a app).

### 2. Rodar a aplicação

```bash
make run
```

A aplicação sobe em `http://localhost:8080`. O Flyway aplica as migrations (V1..V2) automaticamente.

### 3. Endpoints

| Método | Path | Descrição |
|---|---|---|
| `POST` | `/accounts` | Cria uma conta |
| `GET` | `/accounts/{accountId}` | Busca uma conta |
| `POST` | `/transactions` | Cria uma transação |

> 📖 **Swagger**: com a app rodando, a documentação interativa fica em [`/swagger`](http://localhost:8080/swagger) e o spec OpenAPI em [`/v3/api-docs`](http://localhost:8080/v3/api-docs) (gerados automaticamente pelo springdoc).

```bash
# criar conta
curl -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"document_number": "12345678900"}'
# → 201 {"account_id":1,"document_number":"12345678900"}
# → 409 se o document_number já existir (sem consumir id da sequence)

# buscar conta
curl http://localhost:8080/accounts/1
# → 200 {"account_id":1,"document_number":"12345678900"}

# criar transação (voucher de crédito → amount positivo)
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"account_id": 1, "operation_type_id": 4, "amount": 123.45}'
# → 201 {"transaction_id":1,"account_id":1,"operation_type_id":4,"amount":123.45,"event_date":"..."}

# criar transação (compra → amount fica negativo no banco)
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"account_id": 1, "operation_type_id": 1, "amount": 50.00}'
# → 201 ... "amount":-50.00 ...
```

### 4. Rodar os testes

```bash
make test
```

Os testes de integração usam **Testcontainers** — não precisa rodar `make up` antes; um Postgres descartável é iniciado automaticamente, as migrations rodam, e o container é destruído ao final.

---

## Atalhos do Makefile

| Alvo                  | O que faz                                                          |
|-----------------------|--------------------------------------------------------------------|
| `make help`           | Lista todos os alvos                                               |
| `make up`             | Sobe o Postgres (em background) e aguarda healthcheck              |
| `make migration`      | Aplica as migrations Flyway **sem subir a app** (requer `make up`) |
| `make migration-info` | Mostra o status das migrations (aplicadas/pendentes)               |
| `make stop`           | Para o Postgres **preservando os dados** (volume mantido)          |
| `make down`           | Derruba o Postgres e remove o volume (**apaga os dados**)          |
| `make logs`           | Acompanha logs do Postgres                                         |
| `make psql`           | Abre `psql` dentro do container                                    |
| `make run`            | Roda `mvn spring-boot:run` com profile `local`                     |
| `make build`          | `mvn clean package -DskipTests`                                    |
| `make test`           | Roda testes (unit + integração via Testcontainers)                 |
| `make verify`         | `mvn clean verify` (build completo + testes)                       |
| `make install`        | `mvn fmt:format && mvn clean install` (formata + build completo)   |
| `make fmt`            | Formata o código (`fmt-maven-plugin` / google-java-format)         |
| `make clean`          | `mvn clean`                                                        |
| `make reset`          | `down` + `up` (recria o banco do zero)                             |

