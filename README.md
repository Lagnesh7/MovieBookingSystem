# MovieBookingApplication

A simple Spring Boot-based Movie Booking REST API that demonstrates user authentication (JWT), role-based access control (USER / ADMIN), movie/show/theater management and booking workflows.

## Key Features

- User registration and authentication using JWT
- Role-based access control (USER and ADMIN)
- CRUD operations for movies, shows, and theaters
- Booking lifecycle: create, confirm, cancel, and list bookings
- Input DTOs and JPA entities with repositories and services

## Technology Stack

- Java 21
- Spring Boot 3.5.x
- Spring Data JPA
- Spring Security (JWT)
- MySQL (or H2 for testing)
- Maven
- Lombok (compile-time)
- JJWT (io.jsonwebtoken) for token generation/validation

## Repository Layout

- `src/main/java/com/example/MovieBookingApplication` - main application package
  - `controller/` - REST controllers
  - `service/` - business logic and auth services
  - `repository/` - Spring Data JPA repositories
  - `entity/` - JPA entities and enums
  - `dto/` - request/response DTOs
  - `jwt/` - JWT service and authentication filter
  - `security/` - Spring Security configuration
- `src/main/resources/application.properties` - application configuration

## Prerequisites

- Java 21 JDK installed and `JAVA_HOME` set
- Maven 3.6+ installed
- A running MySQL instance (or you can use H2 during development)

## Configuration

1. Copy `src/main/resources/application.properties` to a development configuration or set properties via environment variables.

Minimum properties the application expects (example):

```properties
# application.properties (example)
spring.datasource.url=jdbc:mysql://localhost:3306/movie_booking_db
spring.datasource.username=root
spring.datasource.password=your_db_password
spring.jpa.hibernate.ddl-auto=update

# JWT configuration (required)
jwt.secret=ReplaceThisWithAStrongRandomSecretOfAtLeast256BitsLength
jwt.expiration=3600000 # token lifetime in milliseconds (example: 3600000 = 1 hour)

spring.application.name=MovieBookingApplication

# Optional dev settings
spring.main.banner-mode=off

```

Important notes:
- `jwt.secret` must be sufficiently long for HS256 (at least 256 bits). Do not check secrets into public repos.
- `jwt.expiration` is in milliseconds.

## Build and Run (Windows PowerShell)

Open PowerShell in the repository root (`MovieBookingApplication`) and run:

```powershell
# Build the project
./mvnw clean package -DskipTests

# Run the application
./mvnw spring-boot:run
```

Or run the JAR produced in `target/`:

```powershell
java -jar target/MovieBookingApplication-0.0.1-SNAPSHOT.jar
```

## Running Tests

To run unit/integration tests:

```powershell
./mvnw test
```

## API Endpoints (summary)

Authentication:
- `POST /api/auth/registernormaluser` — Register a normal user
- `POST /api/auth/login` — Authenticate and receive a JWT

Admin (role `ADMIN` required):
- `POST /api/admin/registeradminuser` — Register an admin (protected by role)

Movies:
- `POST /api/movies/addmovie` — Add movie (ADMIN)
- `PUT /api/movies/updatemovie/{id}` — Update movie (ADMIN)
- `DELETE /api/movies/deletemovie/{id}` — Delete movie (ADMIN)
- `GET /api/movies/getallmovies` — Get all movies
- `GET /api/movies/getmoviesbygenre?genre=...` — Get movies by genre
- `GET /api/movies/getmoviesbylanguage?language=...` — Get movies by language
- `GET /api/movies/getmoviesbytittle?tittle=...` — Get movies by title (typo remains in code)

Shows:
- `POST /api/show/createshow` — Create show (ADMIN)
- `GET /api/show/getallshows` — List shows
- `GET /api/show/getshowsbymovie/{id}` — List shows by movie ID
- `GET /api/show/getshowsbytheater/{id}` — List shows by theater ID
- `PUT /api/show/updateshow/{id}` — Update show (ADMIN)
- `DELETE /api/show/deleteshow/{id}` — Delete show (ADMIN)

Theaters:
- `POST /api/theater/addtheater` — Add theater (ADMIN)
- `GET /api/theater/gettheaterbylocation?location=...` — Get theaters by location
- `PUT /api/theater/updatetheater/{id}` — Update theater (ADMIN)
- `DELETE /api/theater/deletetheater/{id}` — Delete theater (ADMIN)

Bookings:
- `POST /api/booking/createbooking` — Create booking (USER)
- `GET /api/booking/getuserbookings/{id}` — Get bookings for a user
- `GET /api/booking/getshowbookings/{id}` — Get bookings for a show
- `PUT /api/booking/{id}/confirm` — Confirm booking
- `PUT /api/booking/{id}/cancel` — Cancel booking
- `GET /api/booking/getbookingsbystatus/{bookingStatus}` — Get bookings by status (`PENDING|CONFIRMED|CANCELLED`)

Note: Some controller method names and routes contain small typos (e.g., "tittle"), and several controllers expect path variables — verify before using in production.

## Security Notes

- Authentication uses JWT tokens created by `JwtService` and validated in `JwtAuthenticationFilter`.
- `jwt.secret` must be set and kept secret. For production, store secrets in environment variables, a secrets manager, or use Spring Cloud Config.
- `SecurityConfig` sets endpoints under `/api/auth/**` as public and `/api/admin/**` restricted to `ADMIN` role.

## Suggested Improvements (before publishing)

- Fix mapping and JPA issues (mappedBy names, `@ElementCollection` for simple lists, repository method names).
- Replace field injection with constructor injection for better testability.
- Add a global `@ControllerAdvice` to map exceptions into consistent HTTP responses.
- Provide example Postman collection or OpenAPI/Swagger documentation.
- Add CI workflow (GitHub Actions) to build, test and publish the artifact.
- Move secrets to environment variables and add `.env.example` (do not commit real secrets).

## Example cURL (login + authenticated request)

```bash
# 1) Login (replace host/port if different)
curl -X POST "http://localhost:8080/api/auth/login" -H "Content-Type: application/json" -d '{"username":"alice","password":"password"}'

# Response contains a JWT, then call a protected endpoint using the token:
curl -H "Authorization: Bearer <JWT_TOKEN>" http://localhost:8080/api/movies/getallmovies
```

## Contributing

Contributions are welcome. Typical workflow:

- Fork the repository
- Create a feature branch `feature/your-feature`
- Run tests and ensure linter/formatting
- Open a PR describing changes

## Contact

For questions about this codebase, provide your contact information here or open an issue in the repository.
