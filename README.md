# Digital Wallet API

Backend project built with Java and Spring Boot, simulating a digital wallet system with money transfers, Redis cache, distributed lock, Kafka events and audit logging.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Redis
- Apache Kafka
- Docker
- JUnit 5
- Mockito
- Maven

## Features

- User creation
- Wallet creation
- Balance lookup
- Money transfer between wallets
- Balance validation
- Transaction persistence
- Redis cache for wallet balance
- Redis distributed lock to avoid concurrent balance updates
- Kafka producer for transfer events
- Kafka consumer for async processing
- Audit log persistence
- Unit tests with JUnit and Mockito

## Architecture Overview

The project follows a layered backend architecture:

```text
Controller
   ↓
Service
   ↓
Repository
   ↓
Database
```

For asynchronous processing:

```text
TransferService
   ↓
Kafka Producer
   ↓
Kafka Topic
   ↓
Kafka Consumer
   ↓
Audit Log
```

For Redis:

```text
Wallet balance query
   ↓
Redis cache
   ↓
PostgreSQL fallback
```

For transfer concurrency:

```text
Transfer request
   ↓
Redis lock
   ↓
Database transaction
   ↓
Cache invalidation
   ↓
Kafka event
```

## Main Business Flow

When a transfer is requested:

1. The system creates a Redis lock for the sender wallet.
2. The sender and receiver wallets are loaded.
3. The sender balance is validated.
4. The balances are updated inside a database transaction.
5. The wallet balance cache is invalidated in Redis.
6. A transaction record is persisted.
7. A transfer completed event is published to Kafka.
8. A Kafka consumer receives the event and saves an audit log.
9. The Redis lock is released.

## Redis Usage

Redis is used for:

### Balance Cache

```text
wallet:balance:{userId}
```

Used to avoid unnecessary database queries when fetching wallet balances.

### Distributed Lock

```text
lock:user:{userId}
```

Used to avoid concurrent transfers changing the same wallet balance at the same time.

## Kafka Usage

Kafka is used to publish transfer events.

Topic:

```text
transfer-completed-topic
```

Example event:

```json
{
  "fromUserId": 1,
  "toUserId": 2,
  "amount": 100.00,
  "occurredAt": "2026-04-28T20:30:00"
}
```

The consumer processes the event asynchronously and stores an audit log.

## Running Infrastructure with Docker

### Redis

```bash
docker run --name redis-wallet -p 6379:6379 -d redis
```

### Zookeeper

```bash
docker run -d \
  --name zookeeper \
  -p 2181:2181 \
  confluentinc/cp-zookeeper:7.5.0 \
  bash -c "zookeeper-server-start /etc/kafka/zookeeper.properties"
```

### Kafka

```bash
docker run -d \
  --name kafka \
  --network wallet-network \
  -p 9092:9092 \
  -e KAFKA_BROKER_ID=1 \
  -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
  -e KAFKA_LISTENERS=INTERNAL://0.0.0.0:29092,EXTERNAL://0.0.0.0:9092 \
  -e KAFKA_ADVERTISED_LISTENERS=INTERNAL://kafka:29092,EXTERNAL://localhost:9092 \
  -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=INTERNAL:PLAINTEXT,EXTERNAL:PLAINTEXT \
  -e KAFKA_INTER_BROKER_LISTENER_NAME=INTERNAL \
  -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
  confluentinc/cp-kafka:7.5.0
```

### Kafka UI

```bash
docker run -d \
  --name kafka-ui \
  -p 8081:8080 \
  --network wallet-network \
  -e KAFKA_CLUSTERS_0_NAME=local \
  -e KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS=kafka:29092 \
  provectuslabs/kafka-ui
```

Access Kafka UI:

```text
http://localhost:8081
```

### RedisInsight

```bash
docker run -d \
  --name redis-insight \
  -p 5540:5540 \
  redis/redisinsight
```

Access RedisInsight:

```text
http://localhost:5540
```

## Application Configuration

Example `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/wallet
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

spring.data.redis.host=localhost
spring.data.redis.port=6379

spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*
spring.kafka.consumer.group-id=wallet-group
spring.kafka.consumer.auto-offset-reset=earliest

logging.level.org.apache.kafka=ERROR
```

## API Endpoints

### Create User

```http
POST /users
```

Request:

```json
{
  "name": "Eduardo",
  "email": "eduardo@email.com",
  "password": "123456"
}
```

### List Users

```http
GET /users
```

### Create Wallet

```http
POST /wallets
```

Request:

```json
{
  "userId": 1,
  "balance": 1000.00
}
```

### Get Wallet by User ID

```http
GET /wallets/{userId}
```

Example:

```http
GET /wallets/1
```

### Transfer Money

```http
POST /transactions/transfer
```

Request:

```json
{
  "fromUserId": 1,
  "toUserId": 2,
  "amount": 100.00
}
```

## Testing

The project includes unit tests with JUnit 5 and Mockito.

Run tests:

```bash
./mvnw test
```

Current tested scenarios:

- Transfer with insufficient balance
- Successful transfer
- Balance debit and credit
- Cache invalidation
- Kafka event publishing
- Redis lock release

## Important Technical Decisions

### Why BigDecimal?

Money values are represented with `BigDecimal` to avoid precision issues from floating point types like `double`.

### Why Redis?

Redis is used for two main reasons:

1. Cache wallet balances and reduce database access.
2. Implement a distributed lock to avoid concurrent balance updates.

### Why Kafka?

Kafka is used to decouple the transfer flow from secondary processes such as audit logging, notifications, analytics or antifraud checks.

### Why Audit Log?

Audit logs help track important business events and simulate a real financial system requirement.

## Future Improvements

- JWT authentication
- Password encryption with BCrypt
- Global exception handler
- Custom business exceptions
- Docker Compose
- Integration tests with Testcontainers
- Idempotency for Kafka consumers
- Dead Letter Topic
- API documentation with Swagger/OpenAPI
- Cloud deployment
