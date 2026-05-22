# 37. ADR: Initialization of the Worker repository

Date: 2024-12-21

## Status

Accepted

## Context

In [ADR 35: Worker database as own Service](ADR_35.md), we discussed the potential of removing the worker repository in the auction house by utilizing a
shared worker pool database service. However, due to current time constraints, we opted not to pursue this approach.
Instead, we must clarify how the worker repository will be managed and how data consistency will be maintained.
Currently:

- Events emitted by the worker pool notify the auction house when workers are added or deleted. The auction house
  updates its worker repository based on these events.
- This approach works well and is sustainable at the current scale of the application.

The primary challenge lies in initializing the worker registry when the auction house is rebooted. In [ADR 35: Worker database as own Service](ADR_35.md), we decided
that a database for the repository was unnecessary, as it would not improve data consistency during auction house
downtime (when changes in the worker pool are missed).
A proposed solution is for the auction house to fetch all existing workers from the worker pool during startup to
initialize its worker registry. Subsequent updates to this registry would be handled through events, as described above.
However, an issue arises if the worker pool is unavailable during auction house startup. We considered two approaches:

1. Enforcing a startup sequence where the auction house waits for the worker pool to become healthy.
2. Decoupling the startup sequence so that the auction house and worker pool can start independently. In this case, the
   worker pool would send an event to the auction house upon its own startup, prompting the auction house to fetch the
   current list of workers.

## Decision

We choose to implement the initialization of the worker registry by:

1. Having the auction house fetch all workers from the worker pool upon startup, without requiring a specific startup
   sequence.
2. Allowing the worker pool to send an event to the auction house upon its startup. This event will prompt the auction
   house to fetch the current list of workers if the auction house has already started.

This approach:

- Enables the independent deployment and adjustment of the auction house and worker pool.
- Avoids strong coupling between the two services.
- Ensures the auction house can initialize its registry regardless of the startup order.

A drawback of this approach is the increased network traffic during startups. However, this is acceptable given the
current scale of payloads and the capacity of the hosting infrastructure.

## Consequences

- API endpoints must be implemented to support the initialization process and allow the auction house to fetch the
  worker data.
- Increased network traffic during startups will occur, but this is manageable with the current virtual machine
  capacity.
- The system gains flexibility in deployment and reduced coupling between services, supporting scalability and
  maintainability in the long term.
- Future considerations might include optimizing the fetching process if startup payload sizes or frequency increase
  significantly.


