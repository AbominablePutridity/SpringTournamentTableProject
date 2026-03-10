# Tournament Management System - Specification

## 1. Project Overview
- **Project Name**: tournament-backend
- **Type**: Spring Boot REST API with Security
- **Core Functionality**: Tournament management with ranking calculation, PDF/DOCX export
- **Target Users**: Tournament organizers, judges, players

## 2. Technology Stack
- Java 17
- Spring Boot 3.2
- Spring Security (JWT authentication)
- PostgreSQL
- Spring Data JPA
- iText7 (PDF generation)
- Apache POI (DOCX generation)
- Maven

## 3. Data Model

### Entities

#### Tournament
- id (Long, PK)
- name (String)
- description (String)
- startDate (LocalDate)
- endDate (LocalDate)
- status (enum: ACTIVE, COMPLETED, ARCHIVED)
- createdAt (LocalDateTime)

#### Player
- id (Long, PK)
- name (String)
- email (String, unique)
- country (String)
- createdAt (LocalDateTime)

#### Judge
- id (Long, PK)
- name (String)
- email (String, unique)
- licenseNumber (String)
- createdAt (LocalDateTime)

#### Match
- id (Long, PK)
- tournamentId (Long, FK)
- player1Id (Long, FK)
- player2Id (Long, FK)
- winnerId (Long, FK, nullable)
- judgeId (Long, FK)
- matchDate (LocalDateTime)
- score (String)
- status (enum: SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED)

#### TournamentStanding (calculated)
- id (Long, PK)
- tournamentId (Long, FK)
- playerId (Long, FK)
- wins (Integer)
- losses (Integer)
- points (Integer)
- rank (Integer)

### Enums
- TournamentStatus: ACTIVE, COMPLETED, ARCHIVED
- MatchStatus: SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED

## 4. Security

### Roles
- ADMIN: Full access
- JUDGE: Manage matches, set winners
- PLAYER: View standings

### JWT Authentication
- /api/auth/login - login endpoint
- /api/auth/register - registration endpoint

## 5. API Endpoints

### Auth
- POST /api/auth/login
- POST /api/auth/register
- GET /api/auth/me

### Tournaments
- GET /api/tournaments - list all
- GET /api/tournaments/{id} - get by id
- POST /api/tournaments - create (ADMIN)
- PUT /api/tournaments/{id} - update (ADMIN)
- DELETE /api/tournaments/{id} - delete (ADMIN)
- POST /api/tournaments/{id}/recalculate - recalculate standings

### Players
- GET /api/players
- GET /api/players/{id}
- POST /api/players
- PUT /api/players/{id}
- DELETE /api/players/{id}

### Judges
- GET /api/judges
- GET /api/judges/{id}
- POST /api/judges
- PUT /api/judges/{id}
- DELETE /api/judges/{id}

### Matches
- GET /api/matches
- GET /api/matches/{id}
- POST /api/matches
- PUT /api/matches/{id}
- PUT /api/matches/{id}/result - set winner (JUDGE)

### Standings
- GET /api/tournaments/{id}/standings - get current standings
- GET /api/tournaments/{id}/export/pdf - export to PDF
- GET /api/tournaments/{id}/export/docx - export to DOCX

## 6. Ranking Algorithm
- Win = 3 points
- Loss = 0 points
- Tie = 1 point (if applicable)
- Standings sorted by points DESC, then wins DESC

## 7. Acceptance Criteria
- [x] JWT authentication works
- [x] Role-based access control
- [x] CRUD operations for all entities
- [x] Recalculate standings endpoint works correctly
- [x] PDF export generates valid document
- [x] DOCX export generates valid document
- [x] PostgreSQL database integration
