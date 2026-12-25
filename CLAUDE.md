# QuickDrop

Learning project: a quick-commerce backend and frontend for concert accessories.
Goal: learn system design and ecommerce patterns, and have a portfolio project
for internships and placements.

## Stack
- Backend: Spring Boot 3, Java 21, Maven, PostgreSQL, Flyway, Redis
- Frontend: React, TypeScript, Vite
- Local: Docker Compose

## Commands
- Start DB and Redis: `docker compose up -d`
- Run backend: `cd backend && ./mvnw spring-boot:run`
- Run tests: `cd backend && ./mvnw test`

## How to work with me
- I am learning. Before writing code, explain each new concept in plain words.
- Make small changes, one build-plan step at a time. Don't jump ahead.
- Ask before adding a new library.
- Schema changes go in new Flyway migrations. Never edit an old migration.
- Money is stored as integer paise, never floats.
- After each step, tell me what to read and how to test it.

## Docs
Requirements, architecture and the build plan are in /docs. Read them first.