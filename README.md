
# SecureVote MVP

A polished Java voting MVP built with Spring Boot, Thymeleaf, Spring Security, JPA, and H2.

## What this version includes

- Multiple logins with role-based access
  - **Admin**: create elections, add candidates, manage users, open/close polls
  - **Voter**: cast one secure vote per election, view results
  - **Auditor**: inspect activity and recent ballot events
- Hashed ballot reference using SHA-256
- Audit trail for key actions
- Modern glassmorphism UI with dashboard screens
- Cloud-ready deployment for free hosting providers

## Demo accounts

- `admin / admin123`
- `rahul / voter123`
- `aditi / voter123`
- `auditor / audit123`

## Tech stack

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Thymeleaf
- H2 Database

## Run locally

### Option 1: Maven

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080/login
```

### Option 2: Build jar

```bash
mvn clean package
java -jar target/securevote-mvp-1.0.0.jar
```

## Free cloud hosting options

### 1. Render
Best simple option for a student MVP.

- Push this project to GitHub
- Create a new **Web Service** on Render
- Build command:

```bash
./mvnw clean package
```

or if Maven is installed on Render:

```bash
mvn clean package
```

- Start command:

```bash
java -jar target/securevote-mvp-1.0.0.jar
```

### 2. Railway
Very easy GitHub deploy flow.

- Create a new Railway project
- Connect the GitHub repo
- Railway detects Java automatically or use the Dockerfile
- Expose the port from `${PORT}`

### 3. Fly.io
Good if you want Docker-based deployment.

## Important MVP note

This is a **strong MVP**, not a production election system.
For a production-grade version, you should add:

- PostgreSQL or MySQL
- Email verification / OTP login
- JWT or session hardening
- CSRF refinement for all forms
- Better exception handling and input validation
- Encrypted persistent audit storage
- Real vote anonymization and cryptographic verification flow
- Docker secrets / environment variables for credentials

## Suggested next upgrades

- Add registration approval workflow
- Add candidate photo upload
- Add downloadable result reports
- Add password reset flow
- Add PostgreSQL persistence
- Add charts on admin dashboard

=======
# MPJ-PROJECT
>>>>>>> 9cd15283ed076fdd54ab3952560c54a1f09f05a2
