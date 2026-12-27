# QuickDrop

Learning project: a quick-commerce backend and frontend for concert accessories.
Goal: learn system design and ecommerce patterns, and have a portfolio project
for internships and placements.

## Stack
- Backend: Spring Boot 4.2.1, Java 25, Maven, PostgreSQL, Flyway
- Frontend: React, TypeScript, Vite
- Local: PostgreSQL installed on this machine (no Docker). Redis is a later goal.

## Commands
- Check Postgres is running: `pg_isready`
- Run backend: `cd backend && ./mvnw spring-boot:run`
- Run tests: `cd backend && ./mvnw test` (wipes and refills the `quickdrop_test` database)
- Run frontend: `cd frontend && npm run dev`

## How to work with me
- I am learning. Before writing code, explain each new concept in plain words.
- Make small changes, one build-plan step at a time. Don't jump ahead.
- Ask before adding a new library.
- Schema changes go in new Flyway migrations. Never edit an old migration.
- Money is stored as integer paise, never floats.
- After each step, tell me what to read and how to test it.

## Docs
Requirements, architecture and the build plan are in /docs. Read them first.
