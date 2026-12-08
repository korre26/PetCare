# PetCare: static frontend + Spring Boot REST API + PostgreSQL in Docker (Java 21)

Frontend: src/main/resources/static (script.js calls /api/... with fetch).
Backend: PetController, AppointmentController -> PetCareService (business rules) -> repositories -> PostgreSQL.
Tables (created by Hibernate, ddl-auto=update): pet, appointment, visit, vaccine (each with a foreign key pet_id), vet_availability.

## Needs
IntelliJ, JDK 21, Docker Desktop (running).

## Run
1. docker compose up -d db      (wait for "healthy" in: docker compose ps)
2. IntelliJ: File > Open > pom.xml > Open as Project, run PetCareApplication
3. http://localhost:8080/  (Ctrl+F5 once)   |   http://localhost:8080/db-info

## API
GET/POST /api/pets, DELETE /api/pets/{id}
GET/POST /api/appointments, PATCH /api/appointments/{id}/status, DELETE /api/appointments/{id}
GET/POST /api/availability, DELETE /api/availability/{id}
GET/POST /api/visits, GET/POST /api/vaccines
Errors: 400 invalid input, 404 not found, 409 conflict (overlapping time); JSON body has "message".

## Inspect the foreign keys
docker exec -it petcare-db psql -U petcare -d petcare -c "\d appointment"
