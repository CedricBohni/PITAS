# 6. ADR - Dynamic Quantum Coupling Communication

Date: 2024-10-19

## Status
Accepted

## Context
We need to consider how we facilitate the communication between different services within the architecture of our
project.

## Decision
We decide to only use synchronous communication between all our services. We acknowledge that this introduces dynamic
quantum coupling and limitations in the interactions between services in our distributed system, for us the ease of
implementation and the possibility to easily model transactional behavior outweigh the disadvantages. In addition to
that, data consistency is less of an issue with synchronous communication.
Asynchronous communication may be adapted in the future as it offers a better performance, however this would also
increase the level of complexity in ensuring data consistency and significantly affect the ease of implementation. Due
to our current capabilities and resources in terms of time and manpower, we decide to remain with synchronous
communication but acknowledge that asynchronous communication may become a viable option in the future.

## Consequences
We accept the level of dynamic quantum coupling introduced in our architecture by our decisions to adapt synchronous
communication and a workflow-based orchestration pattern. No changes were made to the existing architecture, as none
were necessary. 
