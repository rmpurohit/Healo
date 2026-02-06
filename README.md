# Healo - Healthcare Management Platform

A modern, full-stack healthcare management web application that connects patients with doctors across medical specialties and enables secure medical records sharing with laboratories.

## Features

### For Patients
- Browse doctors by medical specialty
- View doctor availability calendars
- Request appointments (30-minute slots)
- Manage lab report permissions
- Grant/revoke access to doctors and laboratories
- Receive real-time notifications

### For Doctors
- Set weekly availability schedules with breaks
- Accept or decline appointment requests (auto-cancel after 3 hours)
- View patient medical reports (with permission)
- Manage patient appointments

### For Laboratories
- Upload patient blood reports
- Manage patient relationships
- View uploaded reports history

## Tech Stack

### Backend
- **Java 21** with **Spring Boot 3.2**
- **Spring Security** with JWT authentication
- **Spring Data JPA** with **PostgreSQL**
- **Flyway** for database migrations
- **Maven** for build management
- **OpenAPI/Swagger** for API documentation

### Frontend
- **Vue.js 3** with Composition API
- **TypeScript** for type safety
- **Pinia** for state management
- **Vue Router** for navigation
- **Tailwind CSS** for styling
- **Vite** for build tooling

### Infrastructure
- **Docker** & Docker Compose
- **PostgreSQL 16**

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose
- Node.js 20+ and pnpm (for frontend)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/yourusername/healo.git
cd healo
```

### 2. Start the database

```bash
docker compose -f docker/docker-compose.yml up -d
```

This starts:
- PostgreSQL on port **5433** (mapped from container's 5432)

Optional tools (use `--profile tools`):
```bash
docker compose -f docker/docker-compose.yml --profile tools up -d
```
- pgAdmin on port 5050 (admin@healo.com / admin)
- MailHog on ports 1025 (SMTP) and 8025 (Web UI)

### 3. Enable pgcrypto extension (required for seed data)

```bash
docker exec -i healo-db psql -U healo -d healo -c "CREATE EXTENSION IF NOT EXISTS pgcrypto;"
```

### 4. Seed the database (optional)

```bash
docker exec -i healo-db psql -U healo -d healo < backend/src/main/resources/db/seed/seed_dummy_data.sql
```

This creates 100 dummy records for each entity (doctors, patients, laboratories, appointments, etc.).

**Test credentials:** All seeded users have the password `Password123!`
- Doctors: `doctor1@healo.test` to `doctor100@healo.test`
- Patients: `patient1@healo.test` to `patient100@healo.test`
- Labs: `lab1@healo.test` to `lab100@healo.test`

### 5. Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### 6. Run the frontend

```bash
cd frontend
pnpm install
pnpm dev
```

The frontend will be available at `http://localhost:5173`

### 7. Access API Documentation

Open `http://localhost:8080/swagger-ui.html` in your browser.

## Quick Start (All Commands)

```bash
# From project root directory

# 1. Start database
docker compose -f docker/docker-compose.yml up -d

# 2. Enable pgcrypto extension
docker exec -i healo-db psql -U healo -d healo -c "CREATE EXTENSION IF NOT EXISTS pgcrypto;"

# 3. Seed database (optional)
docker exec -i healo-db psql -U healo -d healo < backend/src/main/resources/db/seed/seed_dummy_data.sql

# 4. Start backend (in a new terminal)
cd backend && mvn spring-boot:run

# 5. Start frontend (in a new terminal)
cd frontend && pnpm install && pnpm dev
```

## Database Connection

| Property | Value |
|----------|-------|
| Host | localhost |
| Port | 5433 |
| Database | healo |
| Username | healo |
| Password | healo |

## Project Structure

```
healo/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/healo/
│   │   │   │   ├── config/          # Security, CORS, OpenAPI configs
│   │   │   │   ├── common/          # Shared utilities, DTOs, exceptions
│   │   │   │   └── module/
│   │   │   │       ├── auth/        # Authentication & authorization
│   │   │   │       ├── doctor/      # Doctor management
│   │   │   │       ├── patient/     # Patient management
│   │   │   │       ├── laboratory/  # Laboratory management
│   │   │   │       ├── appointment/ # Appointment scheduling
│   │   │   │       ├── availability/# Doctor schedules
│   │   │   │       ├── report/      # Lab reports & permissions
│   │   │   │       └── notification/# Notification service
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/
│   │   └── test/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                        # Vue.js frontend (coming soon)
├── docker/
│   └── docker-compose.yml
└── README.md
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register/doctor` | Register a new doctor |
| POST | `/api/auth/register/patient` | Register a new patient |
| POST | `/api/auth/register/laboratory` | Register a new laboratory |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Logout |

### Doctors
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/doctors` | Get all doctors |
| GET | `/api/doctors/{id}` | Get doctor by ID |
| GET | `/api/doctors/specialty/{specialty}` | Get doctors by specialty |
| GET | `/api/doctors/specialties` | Get all specialties |
| PUT | `/api/doctors/profile/{userId}` | Update doctor profile |

### Availability
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/availability/doctor/{id}` | Get doctor schedule |
| GET | `/api/availability/doctor/{id}/calendar` | Get available slots |
| PUT | `/api/availability/schedule/{userId}` | Set weekly schedule |

### Appointments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/appointments/{patientUserId}` | Create appointment request |
| PATCH | `/api/appointments/{id}/confirm/{doctorUserId}` | Confirm appointment |
| PATCH | `/api/appointments/{id}/cancel/{userId}` | Cancel appointment |
| GET | `/api/appointments/doctor/{userId}` | Get doctor appointments |
| GET | `/api/appointments/patient/{userId}` | Get patient appointments |

### Reports
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/reports/upload/{labUserId}` | Upload lab report |
| GET | `/api/reports/patient/{userId}` | Get patient reports |
| POST | `/api/reports/{id}/permissions/{patientUserId}` | Grant doctor access |
| DELETE | `/api/reports/{id}/permissions/{patientUserId}/{doctorId}` | Revoke access |

### Notifications
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications/{userId}` | Get notifications |
| GET | `/api/notifications/{userId}/unread-count` | Get unread count |
| PATCH | `/api/notifications/{id}/read` | Mark as read |

## Medical Specialties

The system supports the following medical specialties:

- General Practice (Allgemeinmedizin)
- Orthopedics (Orthopädie)
- Dermatology (Dermatologie)
- Ophthalmology (Augenheilkunde)
- ENT (Hals-Nasen-Ohren)
- Cardiology (Kardiologie)
- Neurology (Neurologie)
- Pediatrics (Kinderheilkunde)
- Gynecology (Gynäkologie)
- Psychiatry (Psychiatrie)
- Urology (Urologie)
- Dentistry (Zahnmedizin)
- And more...

## Configuration

Key configuration properties in `application.yml`:

```yaml
jwt:
  secret: your-secret-key
  expiration: 86400000        # 24 hours
  refresh-expiration: 604800000  # 7 days

app:
  appointment:
    auto-cancel-hours: 3      # Auto-cancel after 3 hours
    slot-duration-minutes: 30  # 30-minute slots
  cors:
    allowed-origins: http://localhost:5173
```

## Testing

### Run unit tests
```bash
cd backend
mvn test
```

### Run integration tests
```bash
mvn verify
```

## Development

### Database Migrations

Flyway manages database schema. Add new migrations to:
```
src/main/resources/db/migration/V{version}__{description}.sql
```

### Adding a New Feature

1. Create entity in `module/{name}/entity/`
2. Create repository in `module/{name}/repository/`
3. Create DTOs in `module/{name}/dto/`
4. Create service in `module/{name}/service/`
5. Create controller in `module/{name}/controller/`
6. Add tests

## License

MIT License

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

