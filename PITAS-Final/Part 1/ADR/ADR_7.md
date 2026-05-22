# 7. ADR - Change Architecture

# Microservice Architecture

Date: 2024-10-05

## Status
Accepted

## Context
In the previous architecture we decided to use a service-based architecture. This architecture uses a single database.
To handle all driving characteristics it is necessary to add multiple databases in the future.
## Decision
The architecture will be changed to a microservice.

## Consequences
The services will be constructed with own databases. Also the database access is restricted to the owning service.