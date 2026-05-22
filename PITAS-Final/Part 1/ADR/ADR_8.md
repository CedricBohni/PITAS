# 8. ADR - Data Ownership and Access

# Data Ownership - Single Ownership

Date: 2024-10-12

## Status
Accepted

## Context
In the previous ADR, we adopted a microservice approach, where each service operates with its own distinct database.
According to the General Rule of Thumb (slide 5, lecture 04 Hard Parts II), any service that performs write operations
to a specific table becomes the owner of that table.
This principle works well for single data ownership and ensures that each microservice has complete control and
responsibility over its own data.

## Decision
The architecture will maintain its microservice structure and we decided for a *single ownership* of data for each
service.

## Consequences
Each microservice will have its own dedicated database, enabling it to scale independently and adapt without impacting
the performance of other services. Since each service has its own database, coupling between services is reduced, and
each service has exclusive control over the data. The database schema and transactions for each service are tailored to
meet its unique requirements. As a result, any changes made to one service's database do not affect the others, reducing
the risk of cascading failures across the system. In addition, data consistency will be maintained within the boundaries
of each microservice.
