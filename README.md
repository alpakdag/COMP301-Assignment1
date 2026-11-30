## Smart Vehicle Service & Parts Reservation Platform

**Name:** Alp Akdağ
**Student ID:** 20241604054
**Course:** COMP 301
**Assignment:** Assignment 1

# Smart Vehicle Service & Parts Reservation Platform

## Project Description

A Spring Boot microservice application for managing customers, vehicles and service appointments. The application communicates synchronously with the Parts Inventory Service to check part availability and calculate appointment costs.

## Technologies

- Java 21

- Spring Boot 4.2.0

- Maven

- Spring Data JPA

- H2 Database

- Lombok

- Spring RestClient

## Running the Applications

1. Open both Maven projects in IntelliJ IDEA.

2. Set the project SDK to Java 21.

3. Reload Maven dependencies.

4. Run PartsInventoryApplication on port 8081.

5. Run VehicleServiceApplication on port 8080.

Both applications must be running during normal operation.

## API Endpoints

| Method | Endpoint                               |
| ------ | -------------------------------------- |
| POST   | /api/customers                         |
| POST   | /api/customers/{id}/vehicles           |
| GET    | /api/customers/{id}/vehicles           |
| POST   | /api/appointments                      |
| GET    | /api/appointments/{id}                 |
| GET    | /api/customers/{id}/appointments       |
| GET    | /api/vehicles/{id}/appointments        |
| GET    | /api/customers/{id}/appointments/total |

## Testing Instructions

Run Maven clean and verify to build the project.

Use the requests.http file, Postman or PowerShell to test the REST API endpoints.

Test scenarios:

- Customer registration

- Vehicle registration

- Customer vehicle retrieval

- Appointment creation

- Appointment details retrieval

- Appointment queries by customer and vehicle

- Total appointment cost calculation

- Appointment queries by status and date

- Insufficient stock: HTTP 409

- Unknown part: HTTP 404

- Invalid request: HTTP 400

- Inventory service unavailable: HTTP 503

To test HTTP 503, stop the Parts Inventory Service while keeping the Vehicle Service running.

## Architecture

The application follows a layered architecture consisting of Controller, Service, Repository, Entity, DTO and Remote Client layers.

## Database

The application uses an H2 in-memory database.
