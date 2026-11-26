# PITAS

PITAS is a microservice-based application developed as a group project for the ASSE course at the University of St. Gallen. It brings together distributed systems concepts, asynchronous processing, scheduling, worker orchestration, and ADR-based documentation to provide a modular platform for coordinating jobs across a distributed environment.

> **Status:** This repository is an archive of a finished course project. It is kept for reference and is **not runnable as-is**. See [Running the Project](#running-the-project) for details.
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
- [Exercise Descriptions.md](Exercise%20Descriptions.md) — the original exercise and auction house specifications
- [Project information.md](Project%20information.md) — course notes on adding services, local runs, and VM deployment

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
- [docker-compose.yml](docker-compose.yml) — deployment setup for the course VM (Traefik reverse proxy)
- [docker-compose-local.yml](docker-compose-local.yml) — local setup for all services plus MongoDB
- [docker-compose-local-mongo.yml](docker-compose-local-mongo.yml) — MongoDB and mongo-express only, for running services from the IDE
- [.github/workflows/build-and-deploy.yml](.github/workflows/build-and-deploy.yml) — CI/CD workflow that built the services and deployed them to the course VM

## Technologies

The project uses a combination of technologies and concepts commonly found in distributed backend systems, including:

- Java 21
- Spring Boot
- Maven
- MongoDB
- MQTT (Eclipse Paho) and WebSub for inter-group auction communication
- CoAP (Eclipse Californium) and W3C Thing Descriptions for the IoT workers
- Docker and Docker Compose
- GitHub Actions
- Microservice and hexagonal architecture
- Event-driven and asynchronous processing
- JMeter for performance analysis

## Purpose

PITAS was developed both as a functional software system and as a learning project in software architecture and distributed systems. Beyond implementation, the repository emphasizes architectural reasoning, design trade-offs, and structured documentation through ADRs and changelogs.

## Exploring the Project

1. Read the ADRs to understand the architectural decisions behind the implementation.
2. Review the top-level microservices and worker modules.
3. Check the service-specific README files for the HTTP APIs and usage details.
4. Look at the Part 2 changelog and group reflection for how the design evolved.

## Running the Project

The project cannot be started from this repository without extra work:

- **Configuration files are not included.** The Spring `application*.properties` files are excluded by `.gitignore` and were not carried over when the project moved to this repository. The services and their Dockerfiles depend on them, so builds and startup fail without them.
- **The course infrastructure no longer exists.** The deployment targeted a course VM, and the auction house relied on a shared MQTT broker and WebSub hubs run by the course. The cherrybot and CoAP workers talked to a physical robot arm and sensors on the university network.

To run it again, you would need to write a new properties file for each service (ports, service base URIs, MongoDB connection, MQTT and WebSub endpoints) and provide replacements for the external services. You would also need to swap the deprecated `openjdk:21` base image in the Dockerfiles for an available one such as `eclipse-temurin:21-jre`.

## Notes

- Some features were intentionally simplified or deferred to align with course progression.
- The repository includes both implementation code and academic deliverables.
- The most detailed architectural evolution is documented in the ADRs and the Part 2 changelog.