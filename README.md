# Wallet Service

A Spring Boot microservice for a digital wallet to simulate user balances and basic fund transfers. 
It provides a complete RESTful API for wallet operations with reactive architecture built on Spring WebFlux.

## Project Description

**Wallet Service** is a microservice developed to handle digital wallet operations. It provides features for user account management, balance tracking, and transaction processing.

### Key Capabilities

- **User Account Management:** Create user wallet accounts with unique email addresses
- **Wallet Operations:**
  - Credit (deposit) funds to wallets
  - Debit (withdraw) funds from wallets with balance validation
  - Secure fund transfer between users
- **Transaction Tracking:** Complete audit trail of all wallet operations
- **Balance Management:** Real-time balance inquiry and updates

---

## Dependencies

The project uses Spring Boot 3.3.2 with the following key dependencies:

### Key Dependencies

```xml
<!-- Spring Boot WebFlux -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>

<!-- Spring Data R2DBC - Reactive Database -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-r2dbc</artifactId>
</dependency>

<!-- Validation API -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>

<!-- Relational H2 Database -->
<dependency>
    <groupId>io.r2dbc</groupId>
    <artifactId>r2dbc-h2</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- H2 Database JDBC Driver -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- Spring Boot Test -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- Project Reactor Test -->
<dependency>
    <groupId>io.projectreactor</groupId>
    <artifactId>reactor-test</artifactId>
    <scope>test</scope>
</dependency>
```

### Java Version
- **JDK:** 17

---

## Database Schema Design

The application uses H2 In-Memory Database.

### Tables

#### 'users' Table
 - Stores user account information and wallet balances.

```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    balance DECIMAL(19,2) NOT NULL,
    version BIGINT NOT NULL
);
```

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique incremental user identifier |
| `name` | VARCHAR(255) | NOT NULL | User's full name |
| `email` | VARCHAR(255) | UNIQUE, NOT NULL | User's email address (unique per user) |
| `balance` | DECIMAL(19,2) | NOT NULL | Current wallet balance (in MYR) |
| `version` | BIGINT | NOT NULL | Optimistic locking version for concurrent updates (to prevent race condition during transactions) |

#### 'transactions' Table
 - Stores users' transaction history for auditing.

```sql
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    sender_id BIGINT,
    recipient_id BIGINT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_sender
        FOREIGN KEY (sender_id)
        REFERENCES users(id),
    CONSTRAINT fk_recipient
        FOREIGN KEY (recipient_id)
        REFERENCES users(id),
    CONSTRAINT chk_transaction_type
        CHECK (type IN ('CREDIT','DEBIT','TRANSFER')),
    CONSTRAINT chk_positive_amount
        CHECK (amount > 0),
    CONSTRAINT chk_not_self_transfer
        CHECK (sender_id IS NULL OR recipient_id IS NULL OR sender_id <> recipient_id)
);

-- INDEXING
CREATE INDEX idx_sender_id ON transactions(sender_id);
CREATE INDEX idx_recipient_id ON transactions(recipient_id);
```

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique incremental transaction identifier (formatted as T_XXXXXX) |
| `type` | VARCHAR(20) | NOT NULL, CHECK IN ('CREDIT','DEBIT','TRANSFER') | Transaction type |
| `amount` | DECIMAL(19,2) | NOT NULL, CHECK > 0 | Transaction amount in MYR |
| `sender_id` | BIGINT | FK to users.id | User sending funds (NULL for CREDIT) |
| `recipient_id` | BIGINT | FK to users.id | User receiving funds (NULL for DEBIT) |
| `timestamp` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Time when transaction occurred |

### Transaction Types

- **CREDIT:** Deposit funds into a wallet (sender_id = NULL)
- **DEBIT:** Withdraw funds from a wallet (recipient_id = NULL)
- **TRANSFER:** Fund movements between users (Both sender_id and recipient_id are populated)

### Database Constraints

- Emails must be **unique** across users
- Amounts must be **positive**
- Self-transfers are prevented (sender_id <> recipient_id)
- Optimistic locking using version field to prevent race conditions during concurrent transaction actions.

---

## Getting Started Locally

### Prerequisites

- **Java:** 17 or above
- **Maven:** 3.6 or above
- **Git:** To clone the repository
- **Command Line Terminal:** CMD (Windows), Bash/Zsh (Mac/Linux)

### Step 1: Clone the Repository

```bash
git clone https://github.com/joelng-11/digital-wallet-microservice.git
cd digital-wallet-microservice
```

### Step 2: Build the Project

Using Maven:

```bash
mvn clean install
```

Or using Maven wrapper :

**- Windows:**
```cmd
mvnw.cmd clean install
```

**- Mac/Linux:**
```bash
./mvnw clean install
```

### Step 3: Run the Application

**Option 1: Using Spring Boot Maven Plugin**

```bash
mvn spring-boot:run
```

Or with wrapper:

```bash
./mvnw spring-boot:run
```

**Option 2: Running the JAR file**

First, build the package:

```bash
mvn clean package
```

Then run:

```bash
java -jar target/wallet-service-0.0.1-SNAPSHOT.jar
```

**Option 3: Running in your IDE**

1. Open the project in your desired IDE (Eclipse / IntelliJ / VS Code, etc.)
2. Navigate to `src/main/java/com/xcel/wallet/WalletServiceApplication.java`
3. Right-click and select "Run as Java Application"

### Step 4: Verify the Application is Running

The service will start on `http://localhost:8080`

Check if it's running:

```bash
curl http://localhost:8080/api/users/debug/all
```

Expected response: Empty array `[]` (initially)

---

## API Documentation

### Base URL
```
http://localhost:8080
```

### Response Format

All responses are in JSON format with appropriate HTTP status codes:

- `200 OK`: Successful request
- `201 Created`: Resource created successfully
- `400 Bad Request`: Invalid input
- `404 Not Found`: Resource not found
- `409 Conflict`: Business logic conflict (e.g., insufficient balance)
- `500 Internal Server Error`: Server error

---

### User Account Management Endpoints

#### 1. Create a New User

**Endpoint:** `POST /api/users/create`

**Description:** Create a new user account with initial balance of 0.00 by default.

**Request:**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com"
}
```

**Parameters:**
- `name` (string, REQUIRED): User's full name
- `email` (string, REQUIRED): User's email address (must be **unique**)

**Response (Success - 200 OK):**
```json
{
  "id": 1,
  "name": "JOHN DOE",
  "email": "john.doe@example.com",
  "balance": 0
  "version": 0,
  "amountFormatted": "MYR 0.00"
}
```

**Response (Error - 400 Bad Request):**
```json
{
  "error": "Email taken!"
}
```

**Example with cURL:**
```bash
curl -X POST http://localhost:8080/api/users/create \
  -H 'accept: */*' \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Smith",
    "email": "alice@example.com"
  }'
```

---

#### 2. Get User Details

**Endpoint:** `GET /api/users/{id}`

**Description:** Retrieve details of a specific user by ID.

**Path Parameters:**
- `id` (number, REQUIRED): User ID

**Response (Success - 200 OK):**
```json
{
  "id": 1,
  "name": "JOHN DOE",
  "email": "john.doe@example.com",
  "balance": 1500
  "version": 5,
  "amountFormatted": "MYR 1500.00"
}
```

**Response (Error - 404 Not Found):**
```json
{
  "error": "User not found"
}
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/users/1
```

---

#### 3. Get All Users (Debug)

**Endpoint:** `GET /api/users/debug/all`

**Description:** Retrieve all users in the system (DEBUG).

**Response (Success - 200 OK):**
```json
[
  {
    "id": 1,
    "name": "JOHN DOE",
    "email": "john.doe@example.com",
    "balance": 1500
    "version": 5,
    "amountFormatted": "MYR 1500.00"
  },
  {
    "id": 2,
    "name": "ALICE SMITH",
    "email": "alice@example.com",
    "balance": 2000
    "version": 2,
    "amountFormatted": "MYR 2000.00"
  }
]
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/users/debug/all
```

---

### Wallet Operations Endpoints

#### 1. Credit Wallet (Top-Up / Deposit)

**Endpoint:** `POST /api/wallet/credit`

**Description:** Top-up / Deposit funds to a user's wallet.

**Request:**
```json
{
  "userId": 1,
  "amount": 500.00
}
```

**Parameters:**
- `userId` (number, REQUIRED): User ID to credit
- `amount` (decimal, REQUIRED): Amount to add (must be **positive**)

**Response (Success - 200 OK):**
```json
{
  "id": 1,
  "name": "JOHN DOE",
  "email": "john.doe@example.com",
  "balance": 2000
  "version": 6,
  "amountFormatted": "MYR 2000.00"
}
```

**Response (Error - 404 Not Found):**
```json
{
  "error": "User not found"
}
```

**Response (Error - 400 Bad Request):**
```json
{
  "error": "Amount must be greater than zero"
}
```

**Example with cURL:**
```bash
curl -X POST http://localhost:8080/api/wallet/credit \
  -H 'accept: */*' \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "amount": 500.00
  }'
```

---

#### 2. Debit Wallet (Pay / Withdraw)

**Endpoint:** `POST /api/wallet/debit`

**Description:** Pay / Withdraw funds from a user's wallet (with balance check).

**Request:**
```json
{
  "userId": 1,
  "amount": 100.00
}
```

**Parameters:**
- `userId` (number, REQUIRED): User ID to debit
- `amount` (decimal, REQUIRED): Amount to withdraw (must be **positive** and <= current balance)

**Response (Success - 200 OK):**
```json
{
  "id": 1,
  "name": "JOHN DOE",
  "email": "john.doe@example.com",
  "balance": 1900
  "version": 7,
  "amountFormatted": "MYR 1900.00"
}
```

**Response (Error - 400 Conflict - Insufficient Balance):**
```json
{
  "error": "Insufficient balance"
}
```

**Response (Error - 404 Not Found):**
```json
{
  "error": "User not found"
}
```

**Example with cURL:**
```bash
curl -X POST http://localhost:8080/api/wallet/debit \
  -H 'accept: */*' \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "amount": 100.00
  }'
```

---

#### 3. Transfer Funds

**Endpoint:** `POST /api/wallet/transfer`

**Description:** Transfer funds from one user to another. (Self transfers are restricted)

**Request:**
```json
{
  "senderId": 1,
  "recipientId": 2,
  "amount": 250.00
}
```

**Parameters:**
- `senderId` (number, REQUIRED): User ID sending the funds
- `recipientId` (number, REQUIRED): User ID receiving the funds
- `amount` (decimal, REQUIRED): Amount to transfer (must be **positive**)

**Response (Success - 200 OK):**
```json
{
  "id": 3,
  "txnCode": "T_000003",
  "type": "TRANSFER",
  "amount": 250
  "amountFormatted": "MYR 250.00",
  "senderId": 1,
  "recipientId": 2,
  "timestamp": "2026-03-12T10:50:00"
}
```

**Response (Error - 400 Conflict - Insufficient Balance):**
```json
{
  "error": "Insufficient Balance!"
}
```

**Response (Error - 400 Bad Request - Same User):**
```json
{
  "error": "Sender & Recipient Cannot be the same"
}
```

**Example with cURL:**
```bash
curl -X POST http://localhost:8080/api/wallet/transfer \
  -H 'accept: */*' \
  -H "Content-Type: application/json" \
  -d '{
    "senderId": 1,
    "recipientId": 2,
    "amount": 250.00
  }'
```

---

#### 4. Get User Balance

**Endpoint:** `GET /api/wallet/users/{userId}/balance`

**Description:** Retrieve the current balance of a user wallet.

**Path Parameters:**
- `userId` (number, REQUIRED): User ID

**Response (Success - 200 OK):**
```
1750
```

**Response (Error - 404 Not Found):**
```json
{
  "error": "User not found"
}
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/wallet/users/1/balance
```

---

### Transaction History Endpoints

#### 5. Get Transaction by ID

**Endpoint:** `GET /api/wallet/transactions/{txnId}`

**Description:** Retrieve a specific transaction by transaction ID.

**Path Parameters:**
- `txnId` (number, REQUIRED): Transaction ID

**Response (Success - 200 OK):**
```json
{
  "type": "TRANSFER",
  "amount": 250
  "senderId": 1,
  "recipientId": 2,
  "timestamp": "2026-03-12T10:50:00",
  "txnCode": "T_000003",
  "amountFormatted": "MYR 250.00"
}
```

**Response (Error - 404 Not Found):**
```json
{
  "error": "Transaction not found"
}
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/wallet/transactions/3
```

---

#### 6. Get Transactions Sent by User

**Endpoint:** `GET /api/wallet/users/{userId}/transactions/sent`

**Description:** Retrieve all transactions of which funds were sent by a user (debits and transfers).

**Path Parameters:**
- `userId` (number, REQUIRED): User ID

**Response (Success - 200 OK):**
```json
[
  {
    "type": "DEBIT",
    "amount": 100
    "senderId": 1,
    "recipientId": null,
    "timestamp": "2026-03-12T10:45:00",
    "txnCode": "T_000001",
    "amountFormatted": "MYR 100.00"
  },
  {
    "type": "TRANSFER",
    "amount": 250
    "senderId": 1,
    "recipientId": 2,
    "timestamp": "2026-03-12T10:50:00",
    "txnCode": "T_000003",
    "amountFormatted": "MYR 250.00"
  }
]
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/wallet/users/1/transactions/sent
```

---

#### 7. Get Transactions Received by User

**Endpoint:** `GET /api/wallet/users/{userId}/transactions/received`

**Description:** Retrieve all transactions of which funds were received by a user (credits and transfers).

**Path Parameters:**
- `userId` (number, required): User ID

**Response (Success - 200 OK):**
```json
[
  {
    "type": "CREDIT",
    "amount": 500
    "senderId": null,
    "recipientId": 1,
    "timestamp": "2026-03-12T10:40:00",
    "txnCode": "T_000002",
    "amountFormatted": "MYR 500.00"
  }
]
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/wallet/users/1/transactions/received
```

---

#### 8. Get All Transactions (Debug)

**Endpoint:** `GET /api/wallet/debug/all/transactions`

**Description:** Retrieve all transactions in the system (DEBUG).

**Response (Success - 200 OK):**
```json
[
  {
    "type": "CREDIT",
    "amount": 500
    "senderId": null,
    "recipientId": 1,
    "timestamp": "2026-03-12T10:40:00",
    "txnCode": "T_000001",
    "amountFormatted": "MYR 500.00"
  },
  {
    "type": "DEBIT",
    "amount": 100
    "senderId": 1,
    "recipientId": null,
    "timestamp": "2026-03-12T10:45:00",
    "txnCode": "T_000002",
    "amountFormatted": "MYR 100.00"
  },
  {
    "type": "TRANSFER",
    "amount": 250
    "senderId": 1,
    "recipientId": 2,
    "timestamp": "2026-03-12T10:50:00".
    "txnCode": "T_000003",
    "amountFormatted": "MYR 250.00"
  }
]
```

**Example with cURL:**
```bash
curl http://localhost:8080/api/wallet/debug/all/transactions
```

---

## Configuration

### Application Properties

The application is configured through settings in `src/main/resources/application.properties`:

```properties
# Application Config
spring.application.name=wallet-service

# H2 Database Config (In-memory)
spring.r2dbc.url=r2dbc:h2:mem:///walletdb
spring.r2dbc.username=sa
spring.r2dbc.password=

# H2 Console (for debugging)
spring.h2.console.enabled=true

# SQL Initialization
spring.sql.init.mode=always

# Logger Config
logging.level.root=INFO
```

---

### Debug Mode

Enable debug logging:

```bash
# Via properties
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.xcel.wallet=DEBUG"

# Via application.properties
logging.level.com.xcel.wallet=DEBUG
logging.level.org.springframework.web=DEBUG
```

Then view logs for detailed error messages.

## Testing

Run the test suite:

```bash
mvn test
```

Test files:
- `WalletServiceApplicationTests.java`
- `UserServiceTest.java`
- `WalletServiceTest.java`

## Building & Deployment

### Development Build

```bash
mvn clean install

# Skip tests for faster build
mvn clean install -DskipTests
```

### Production Build

```bash
mvn clean package -DskipTests -X
```

### Running the JAR

```bash
java -jar target/wallet-service-0.0.1-SNAPSHOT.jar
java -Dserver.port=8081 -jar target/wallet-service-0.0.1-SNAPSHOT.jar
java -Xmx512m -Xms256m -jar target/wallet-service-0.0.1-SNAPSHOT.jar
```

---

## Testing the API

You can test the API endpoints using several tools:

### Using cURL

```bash
# Create users
curl -X POST http://localhost:8080/api/users/create \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@test.com"}'

# Credit account
curl -X POST http://localhost:8080/api/wallet/credit \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"amount":1000}'

# Check balance
curl http://localhost:8080/api/wallet/users/1/balance

# View all transactions
curl http://localhost:8080/api/wallet/debug/all/transactions
```

### Using Swagger UI

1. Go to `http://localhost:8080/webjars/swagger-ui/index.html`
2. Test each endpoint in sequence of user creation, credit, debit, transfer, and transaction retrieval

### Using Postman

1. Import API endpoints into Postman
2. Create a collection with the following requests
3. Use environment variables for base URL: `{{baseUrl}}/api`
4. Test each endpoint in sequence of user creation, credit, debit, transfer, and transaction retrieval

### Running Unit Tests

```bash
# Run all test classes
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest
```

---

**Author:** Joel Ng Min Zhi

**Last Updated:** March 13, 2026
