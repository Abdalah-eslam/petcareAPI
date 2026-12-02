# PetCare API

A RESTful backend API for a veterinary clinic management system. It handles user registration and authentication (Patients, Doctors, Admins), doctor scheduling, and appointment booking with automatic conflict detection.

## Features

- **Role-based user management** — three user types (`Patient`, `Doctor`, `Admin`) built on a shared `User` entity using JPA table-per-class inheritance.
- **JWT authentication** — stateless auth using Spring Security OAuth2 Resource Server with HS256 JWT tokens (15-minute expiry), BCrypt password hashing.
- **Doctor schedules** — weekly availability windows per doctor (`dayOfWeek`, `startTime`, `endTime`, `slotDuration`).
- **Appointment booking** — patients book appointments that are validated against doctor working hours and existing bookings to prevent double-booking.
- **Daily schedule view** — endpoint returning a doctor's shifts for a given date with the bookings inside each shift.
- **Appointment status tracking** — `BOOKED`, `WAITING`, `CALLED`, `IN_PROGRESS`, etc.
- **Consistent API responses** — all endpoints return a unified `ResponseAPI` envelope; DTOs/records used for request/response mapping.

## Tech Stack

- **Java 21**
- **Spring Boot 4** (Web MVC, Data JPA, Security, Validation, OAuth2 Resource Server)
- **Spring Security + JWT** (HS256)
- **MySQL** database
- **Lombok**, **ModelMapper**
- **Maven**

## Project Structure

```
src/main/java/org/petcare/petcare/
├── Controller/          # REST controllers (Users, Appointment, doctorSchedule)
├── Service/             # Business logic (userService, AppointmentService, DoctorAvailabilityService)
├── Repository/          # Spring Data JPA repositories
├── Models/              # JPA entities (User, Patient, Doctor, Admin, Appointment, DoctorSchedule, Address)
├── Request/             # Request DTOs / records
├── Response/            # Response DTOs / records
├── DTO/                 # Output DTOs (UserDto, PatientDto, DoctorDto, AdminDto)
├── Mapper/              # Entity ↔ DTO mapping (ModelMapper)
├── Factory/             # User factory for role-based registration
├── Security/            # JWT service, security config, custom UserDetails
├── Enums/               # AppointmentStatus
├── Exeption/            # Custom exceptions + global handler
└── utils/               # URL mapping constants
```

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the included `mvnw` wrapper)
- MySQL 8 running locally

### Setup

1. Create the database:

```sql
CREATE DATABASE petcare;
```

2. Configure `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/petcare
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
jwt.secret=YOUR_SECRET_KEY
```

> **Note:** `jwt.secret` should be a long random string (Base64-encoded recommended). Never commit real credentials to version control — consider moving them to environment variables.

3. Run the application:

```bash
./mvnw spring-boot:run
```

The API runs on **http://localhost:8081**.

## API Overview

Base path: `/api/v1`

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/user/login` | Login, returns JWT | Public |
| PUT | `/user/{id}` | Update user profile | Authenticated |
| GET | `/user/{id}` | Get user by ID | Authenticated |
| POST | `/patient` | Register a patient | Authenticated |
| GET | `/patient` | List all patients | Authenticated |
| GET | `/patient/{id}/today` | Patient's appointments today | Patient/Admin |
| POST | `/doctor` | Register a doctor | Authenticated |
| GET | `/doctor` | List all doctors | Authenticated |
| GET | `/doctor/{id}/schedule?date=` | Doctor's daily schedule | Doctor/Admin |
| GET | `/doctor/{id}/today?date=` | Doctor's appointments for a date | Doctor/Admin |
| POST | `/admin` | Register an admin | Authenticated |
| GET | `/admin` | List all admins | Authenticated |
| POST | `/appointment` | Book an appointment | Patient/Admin |
| GET | `/appointment` | List all appointments | Authenticated |
| GET | `/appointment/{id}` | Get appointment by ID | Authenticated |
| GET | `/appointment/appointment/{NO}` | Get appointment by number | Authenticated |
| PUT | `/appointment/{id}` | Update appointment | Authenticated |
| DELETE | `/appointment/{id}` | Delete appointment | Authenticated |
| POST | `/doctor/schedules` | Create doctor schedule | Doctor/Admin |
| GET | `/doctor/schedules/{id}` | Get schedule by ID | Doctor/Admin |
| PUT | `/doctor/schedules/{id}` | Update schedule | Doctor/Admin |
| DELETE | `/doctor/schedules/{id}` | Delete schedule | Doctor/Admin |

### Example: Login

```bash
curl -X POST http://localhost:8081/api/v1/user/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password"}'
```

Response includes a `token` — pass it as `Authorization: Bearer <token>` on subsequent requests.

### Example: Book an Appointment

```bash
curl -X POST http://localhost:8081/api/v1/appointment \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "doctorId": 1,
    "date": "2026-12-10",
    "startTime": "10:00",
    "endTime": "10:30",
    "reason": "Checkup"
  }'
```

## Business Rules

- Appointments must fall **within a doctor's scheduled working hours** for that day of the week.
- **Overlapping appointments are rejected** — the same doctor cannot have two active bookings at the same time.
- Only `BOOKED`, `WAITING`, `CALLED`, and `IN_PROGRESS` appointments block a time slot.
- Appointment numbers are generated automatically (`APT-<phone>-<timestamp>`).

## License

This project is for educational purposes.
