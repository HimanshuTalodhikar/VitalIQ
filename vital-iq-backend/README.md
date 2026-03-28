# VitalIQ Backend Microservices

Production-ready backend for the VitalIQ AI-Powered Health Application.

## Architecture

Built using Spring Boot 3.2.x and Spring Cloud 2023.x.

Microservices Included:
1. **Config Server** (Port 8888) - Centralized configuration.
2. **Discovery Server** (Port 8761) - Netflix Eureka for service registry.
3. **API Gateway** (Port 8080) - Entry point & JWT Validator.
4. **User Service** (Port 8081) - Auth and profile management (PostgreSQL).
5. **Report Service** (Port 8082) - Report metadata & upload (MongoDB -> S3 mock). Kafka Producer.
6. **Analysis Service** (Port 8083) - Mock AI Inference. Kafka Consumer/Producer.
7. **Recommendation Service** (Port 8084) - Caches recommendations in Redis.
8. **Notification Service** (Port 8085) - Mock Email sender.

## Running Locally

1. Start Infrastructure (Databases, Kafka, Redis, Prometheus, Grafana):
   ```bash
   docker-compose up -d
   ```
2. Build the project:
   ```bash
   mvn clean install -DskipTests
   ```
3. Run each microservice manually via your IDE or `java -jar` in this order:
   - Config Server
   - Discovery Server
   - User Service, Report Service, Analysis Service, Recommendation Service, Notification Service 
   - API Gateway

## AWS Production Mapping
- **API Gateway**: AWS API Gateway + Network Load Balancer -> Webflux Gateway.
- **Service Discovery**: AWS CloudMap or stick to Eureka in EKS.
- **PostgreSQL**: Amazon RDS for PostgreSQL.
- **MongoDB**: Amazon DocumentDB or MongoDB Atlas.
- **Redis**: Amazon ElastiCache for Redis.
- **Kafka**: Amazon MSK (Managed Streaming for Apache Kafka).
- **File Storage**: Amazon S3.
- **Orchestration**: Amazon EKS (Kubernetes cluster).
- **Monitoring**: AWS Managed Prometheus and Grafana.

## Kubernetes
Configurations for local Minikube / AWS EKS deployment are provided in the `/kubernetes` directory.
