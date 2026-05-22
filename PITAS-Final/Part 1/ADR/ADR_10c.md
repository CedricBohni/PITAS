# 10c. ADR - Dynamic Quantum Coupling Consistency

Date: 2024-10-19

## Status
Accepted

## Context
We need to consider how we ensure consistency across the architecture of our project.

## Decision
We decide to use event-based synchronization to ensure eventual consistency in our software, more specifically events
are used to maintain the consistency between services, e.g. scheduler and worker list. The scheduler is responsible for
monitoring consistency overall, which also means that all information and updates need to be passed through the
scheduler. We therefore make use of the BASE technique within our distributed environment. We believe that atomic
consistency would be more reasonable in a monolithic architecture. We accept that with eventual consistency there is a
soft state that includes some temporal inconsistency, because eventual consistency provides a better performance which
is more important to us.

## Consequences
No major architectural changes were necessary as we have already implemented event-based synchronization to ensure
eventual consistency in our project. However, we resolved the partnership between the job list and worker list services,
because all information should flow through the scheduler in order to ensure consistency. Due to the services
architecture, it is also highly unlikely that we will adapt atomic consistency in the future.  
