# 36. ADR: Job-List database as own Service

Date: 2024-12-14

## Status

Accepted

## Context

As outlined in [ADR 35: Worker database as own Service](ADR_35.md), the architecture was updated to transition from each service maintaining its own
database to a shared database specifically for workers. Currently, a similar architecture is used for the job list. The
job list contains all job data, while the scheduler maintains a redundant table mapping jobs to assigned workers.
Additionally, the auction house must request job-related information via the scheduler, creating inefficiencies and
duplication of effort.
![Architecture](ADR%20Images/ADR%2035_1.png)

## Decision

We have decided to implement a dedicated service for the jobs database, following the same principles as the worker
database service described in [ADR 35: Worker database as own Service](ADR_35.md). This approach offers the same advantages, such as eliminating
redundant data, improving data integrity, and reducing the dependency on intermediary services like the scheduler.
However, it also comes with similar disadvantages, such as the potential single point of failure introduced by the
shared database.
Once implemented, the architecture will evolve as follows to reflect these adjustments.

![Architecture](ADR%20Images/ADR%2035_2.png)

## Consequences

Because of this decision, a new service must be created to manage the centralized database. This service will be hosted
in a separate container to ensure isolation and scalability. While this implementation promises significant
improvements, time constraints make it impractical to execute within the scope of the current module. Therefore, this
change will not be implemented at this stage.

