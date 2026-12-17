# Lab 11 - Spring Boot Actuator & Spring Boot Admin Server

Standalone implementation of Spring Boot Actuator + Spring Boot Admin Server, kept separate from `EAD` (Lab 10) to avoid port (`8081`, `8888`), database (MySQL vs MongoDB), and Spring Boot version (`4.2.0` vs `3.3.0`) conflicts.

## Projects
- **`admin-server`** (port `8888`): Spring Boot Admin Server UI dashboard (`@EnableAdminServer`).
- **`OrderService`** (port `8081`): MongoDB-backed Orders REST API (`/api/orders`) with Spring Boot Actuator and Spring Boot Admin Client.

## Prerequisites
- Java 17
- MongoDB running on `mongodb://localhost:27017` (database: `orderdb`, collection: `orders`)

## How to Run
1. Start MongoDB on `localhost:27017`.
2. Start **admin-server**:
   ```powershell
   cd C:\Users\user\Desktop\Lab11-Actuator-Admin\admin-server
   .\mvnw.cmd spring-boot:run
   ```
3. Start **OrderService**:
   ```powershell
   cd C:\Users\user\Desktop\Lab11-Actuator-Admin\OrderService
   .\mvnw.cmd spring-boot:run
   ```

## Endpoints to Test
- **Admin Dashboard**: `http://localhost:8888`
- **Admin Server Actuator**: `http://localhost:8888/actuator`, `/actuator/health`, `/actuator/metrics`, `/actuator/beans`
- **OrderService API**:
  - `POST http://localhost:8081/api/orders`
  - `GET http://localhost:8081/api/orders/allorders`
  - `GET http://localhost:8081/api/orders/customer/{customerId}`
  - `PUT http://localhost:8081/api/orders/{id}`
  - `DELETE http://localhost:8081/api/orders/{id}`
- **OrderService Actuator**:
  - `http://localhost:8081/actuator`
  - `http://localhost:8081/actuator/info`
  - `http://localhost:8081/actuator/health`
  - `http://localhost:8081/actuator/beans`
  - `http://localhost:8081/actuator/metrics`
  - `http://localhost:8081/actuator/httpexchanges`
