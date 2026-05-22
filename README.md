# PITAS

PITAS is a microservice-based application developed as part of a university project. It brings together distributed systems concepts, asynchronous processing, scheduling, worker orchestration, and ADR-based documentation to provide a modular platform for coordinating jobs across a distributed environment.
## Team

**Group 2 - 1**

- **Cédric Dominique Bohni** — [cedricdominique.bohni@student.unisg.ch](mailto:cedricdominique.bohni@student.unisg.ch)
- **Rico Städeli** — [rico.staedeli@student.unisg.ch](mailto:rico.staedeli@student.unisg.ch)

## Overview

The project is organized around multiple Spring Boot microservices and standalone workers. In addition to the implementation itself, the repository also includes course deliverables such as exercises, Architecture Decision Records (ADRs), a changelog, and a group reflection documenting design choices and development progress.

## Highlights

### Part 2

- Asynchronous handling of crawling — [ADR 31](PITAS-Final/Part%202/ADR/ADR_31.md)
- Scheduled crawling — [ADR 30](PITAS-Final/Part%202/ADR/ADR_30.md)
- Shared UUIDs for auctions, workers, and scheduler — [ADR 21](PITAS-Final/Part%202/ADR/ADR_21.md)
- Status handling for unassigned jobs — [ADR 38](PITAS-Final/Part%202/ADR/ADR_38.md)
- Credit system — [ADR 20](PITAS-Final/Part%202/ADR/ADR_20.md)
- Rerun logic for unassigned jobs — [ADR 38](PITAS-Final/Part%202/ADR/ADR_38.md)
- Worker-added event handling — [ADR 37](PITAS-Final/Part%202/ADR/ADR_37.md)
- Initialization of auction house workers from the worker pool database — [ADR 37](PITAS-Final/Part%202/ADR/ADR_37.md)

### Part 1

- Asynchronous handling of events for improved responsiveness — [ADR 15](PITAS-Final/Part%201/ADR/ADR_15.md)
- JMeter analysis comparing synchronous and asynchronous event handling
- Robust application-level error handling
- Implemented functionalities: **US1, US3, US4, US5 (simplified), US7, US9**
- Deferred implementation of **US2** for later treatment of consistency and distributed systems
- Reassessment of **US4** depending on requirement changes
- Extended unit and service test coverage
- Added value through asynchronous handling for long-running tasks

## ADRs and Documentation

Architecture Decision Records are separated by course part:

- [ADRs Part 1](PITAS-Final/Part%201/ADR)
- [ADRs Part 2](PITAS-Final/Part%202/ADR)

Additional documentation includes:

- [Changelog](PITAS-Final/Part%202/Changelog.md)
- [Group Reflection](PITAS-Final/Part%202/Group%20Reflection.md)

## Project Structure

### Course Deliverables

The `PITAS-Final` directory contains written submissions, ADRs, and exercise material from the course.

- [Part 1](PITAS-Final/Part%201)
  - [ADRs](PITAS-Final/Part%201/ADR)
  - [Ex-1-2](PITAS-Final/Part%201/Ex-1-2)
  - [Ex-5](PITAS-Final/Part%201/Ex-5)
- [Part 2](PITAS-Final/Part%202)
  - [ADRs](PITAS-Final/Part%202/ADR)
  - [Ex-7 & 8](PITAS-Final/Part%202/Ex-7%20&%208)
  - [Ex-9](PITAS-Final/Part%202/Ex-9)
  - [Ex-10 & 11](PITAS-Final/Part%202/Ex-10%20&%2011)
  - [Changelog](PITAS-Final/Part%202/Changelog.md)
  - [Group Reflection](PITAS-Final/Part%202/Group%20Reflection.md)

### Microservices

Each core service is implemented as a standalone Spring Boot project.

- [pitas-jobs](pitas-jobs) — job management service, with its own [README](pitas-jobs/README.md)
- [pitas-auction-house](pitas-auction-house) — auction house service, with its own [README](pitas-auction-house/README.md)
- [pitas-scheduler](pitas-scheduler) — scheduling service, with its own [README](pitas-scheduler/README.md)
- [pitas-worker-pool](pitas-worker-pool) — worker pool service, with its own [README](pitas-worker-pool/README.md)

Each microservice includes source code under `src/` and its own Maven configuration via `pom.xml`.

### Workers

The repository also contains standalone worker implementations for specific tasks.

- [worker-adder](worker-adder) — adds two integers
- [worker-joker](worker-joker) — returns a joke for a given category
- [worker-cherrybot](worker-cherrybot) — controls a UFACTORY xArm7 robot using its Thing Description
- [worker-coap](worker-coap) — reads sensor data over CoAP using a Thing Description

### Additional Components

- [app](app) — a simple Spring Boot web service based on the official Spring tutorial
- [docker-compose.yml](docker-compose.yml) — deployment setup for all services
- [docker-compose-local.yml](docker-compose-local.yml) — local deployment setup
- [.github/workflows/build-and-deploy.yml](.github/workflows/build-and-deploy.yml) — CI/CD workflow for build and deployment

## Technologies

The project uses a combination of technologies and concepts commonly found in distributed backend systems, including:

- Java
- Spring Boot
- Maven
- Docker and Docker Compose
- GitHub Actions
- Microservice architecture
- Event-driven and asynchronous processing
- JMeter for performance analysis

## Purpose

PITAS was developed both as a functional software system and as a learning project in software architecture and distributed systems. Beyond implementation, the repository emphasizes architectural reasoning, design trade-offs, and structured documentation through ADRs and changelogs.

## Getting Started

To explore the project:

1. Review the top-level microservices and worker modules.
2. Check the service-specific README files for setup and usage details.
3. Use the Docker Compose files to run the system locally.
4. Read the ADRs to understand the architectural decisions behind the implementation.

## Notes

- Some features were intentionally simplified or deferred to align with course progression.
- The repository includes both implementation code and academic deliverables.
- The most detailed architectural evolution is documented in the ADRs and the Part 2 changelog.