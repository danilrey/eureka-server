# Eureka Discovery Server — Setup Guide

Service discovery registry (`@EnableEurekaServer`) for the Gym CRM microservices ecosystem.

## Prerequisites

- Java 17+
- Apache Maven 3.9+

## 1. Run Locally

Start the discovery server with Maven (defaults to the `local` profile on port `8761`):

```bash
mvn spring-boot:run
```

## 2. Configuration

Environment variables (optional overrides):

| Variable | Default | Description |
| --- | --- | --- |
| `SERVER_PORT` | `8761` | HTTP port of the Eureka server |
| `EUREKA_HOSTNAME` | `localhost` (`eureka-server` in `docker` profile) | Hostname advertised in `defaultZone` |
| `EUREKA_SELF_PRESERVATION` | `true` (`false` in `local`/`dev`) | Enables Eureka self-preservation mode |
| `EUREKA_WAIT_TIME_MS` | `0` | Wait time when peer sync is empty |
| `SPRING_PROFILES_ACTIVE` | `local` | Active profile (`local`, `dev`, `stg`, `prod`, `docker`) |

## 3. Verify Service

- **Eureka Dashboard:** `http://localhost:8761/`
- **Eureka Registry API:** `http://localhost:8761/eureka/apps` (send `Accept: application/json` for JSON)
- **Health Check:** `http://localhost:8761/actuator/health`

All `/eureka/**` API requests support and propagate the `X-Transaction-Id` header for correlated logging (`[transactionId=...]`).

## 4. Registering Client Microservices

Add `spring-cloud-starter-netflix-eureka-client` to a client microservice (for example, `gym-crm` or the trainer workload service) and configure:

```properties
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.instance.instance-id=${spring.application.name}:${random.value}
```

## 5. Build and Test

```bash
mvn clean test package
```
