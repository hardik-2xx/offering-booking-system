# Global Class Offering Booking System

## Overview

This project is a backend service for a global live-learning platform where teachers conduct online classes for students across different countries and timezones.

The system supports:

* Course management
* Offering/Section management
* Session scheduling
* Parent bookings
* Conflict detection
* Timezone-aware scheduling
* Concurrent booking protection

---

## Tech Stack

* Java 25
* Spring Boot 3.5.x
* Spring Data JPA
* PostgreSQL 17
* Maven
* Lombok

---

## Project Structure

```text
controller/
service/
service/impl/
repository/
entity/
dto/
exception/
config/
```

---

## Core Entities

### Teacher

Stores teacher information and timezone.

### Parent

Stores parent information and timezone.

### Course

Represents a course such as:

* Python Coding
* Art Drawing
* Public Speaking

### Offering

A schedulable version of a course.

Examples:

* Saturday Batch
* Evening Batch
* Summer Camp

### Session

Individual class occurrences belonging to an offering.

### Booking

Represents a parent booking an offering.

---
## Backend Architecture

![Backend Architecture](docs/backend-architecture-diagram.png)

---

## Database Design

Relationship Diagram

```text
Teacher
   |
   | 1:N
   |
Offering
   |
   | 1:N
   |
Session

Course
   |
   | 1:N
   |
Offering

Parent
   |
   | 1:N
   |
Booking
   |
   | N:1
   |
Offering
```

---

## Timezone Handling

The system is designed to support teachers and parents located in different timezones.

### Session Creation

Each teacher has a configured timezone stored in the database.

When creating a session:

1. The teacher submits session times as local date-times.
2. The backend retrieves the teacher's timezone.
3. Local date-times are converted to UTC (`Instant`).
4. UTC values are stored in PostgreSQL using `TIMESTAMP WITH TIME ZONE`.

Example:

Teacher Timezone:

Asia/Kolkata

Input:

2026-06-07 18:00

Stored:

2026-06-07T12:30:00Z

### Session Retrieval

Each parent also has a configured timezone stored in the database.

When parents view offerings or bookings:

1. Session timestamps are retrieved from the database in UTC.
2. UTC timestamps are converted to the parent's configured timezone.
3. Parent-facing APIs return session schedules in the parent's local timezone.

Example:

Stored UTC:

2026-06-07T12:30:00Z

Parent Timezone:

America/New_York

Displayed:

2026-06-07T08:30:00-04:00

### Design Approach

The system follows the common production pattern:

Teacher Local Time
→ UTC Storage
→ Parent Local Time Display

This approach eliminates timezone ambiguity, simplifies conflict detection, and ensures consistent scheduling across different geographical regions.

---

## Concurrency Handling

Booking operations are executed inside database transactions.

To prevent race conditions during concurrent booking attempts:

* Booking service uses @Transactional.
* Parent records are locked using pessimistic locking during booking operations.
* Conflict checks are performed inside the transaction before booking creation.

This helps ensure data consistency under simultaneous booking requests.

---

## Conflict Detection Logic

Parents book entire offerings.

Before creating a booking:

1. All sessions of the requested offering are retrieved.
2. All sessions from the parent's existing bookings are retrieved.
3. Session overlap detection is performed.

Overlap condition:

newSession.start < existingSession.end

AND

existingSession.start < newSession.end

If any overlap exists, booking is rejected.

---

## APIs

### Teacher APIs

#### Create Offering

POST /api/offerings

#### Add Session

POST /api/offerings/{offeringId}/sessions

#### Get Teacher Offerings

GET /api/offerings/teacher/{teacherId}

---

### Parent APIs

#### Get Available Offerings

GET /api/offerings/parents/{parentId}/available-offerings

#### Book Offering

POST /api/parents/{parentId}/book/{offeringId}

#### Get Bookings

GET /api/parents/{parentId}/bookings

---

## Error Handling

Global exception handling is implemented using @RestControllerAdvice.

Handled cases:

* Resource not found
* Invalid booking requests
* Validation failures

---

## Assumptions

* Authentication is out of scope.
* Teachers and parents are pre-seeded for testing.
* Offerings have no capacity limits.
* Parents book entire offerings, not individual sessions.
* Session times are stored in UTC and converted to the appropriate user timezone when returned by APIs.

---

## Setup Instructions

### 1. Clone Repository

```bash
git clone <repository-url>
cd booking-system
```

### 2. Create Database

```bash
psql postgres
```

```sql
CREATE DATABASE undoschool_booking_system_db;
```

### 3. Configure Database

Update:

```properties
src/main/resources/application.properties
```

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/undoschool_booking_system_db
spring.datasource.username=<your-postgres-username>
spring.datasource.password=<your-postgres-password>
```

### 4. Run Application

```bash
mvn spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

---

## Seed Data

To simplify API testing, sample data is automatically inserted during application startup using a `CommandLineRunner` implementation (`DataInitializer`).

The data is inserted only when the corresponding tables are empty.

### Seeded Teachers

| ID | Name         | Timezone      |
| -- | ------------ | ------------- |
| 1  | John Smith   | Asia/Kolkata  |
| 2  | Sarah Wilson | Europe/London |

### Seeded Parents

| ID | Name          | Timezone         |
| -- | ------------- | ---------------- |
| 1  | Alice Johnson | America/New_York |
| 2  | Bob Lee       | Asia/Singapore   |

### Seeded Courses

| ID | Name            |
| -- | --------------- |
| 1  | Python Coding   |
| 2  | Public Speaking |

This seed data allows the APIs to be tested immediately after application startup without requiring manual database inserts.

Example:

* `teacherId = 1`
* `parentId = 1`
* `courseId = 1`

can be used directly when creating offerings, sessions, and bookings.

## Future Improvements

* JWT Authentication
* Role-based authorization
* Capacity management
* Docker deployment
* CI/CD pipeline
* Integration tests
* Swagger/OpenAPI documentation
* Optimized query fetching strategies
* Hosted deployment