# 9. ADR: Context Mapping - Relationship 1 - Update

# Scheduler, Worker List, Job List Update

Date: 2024-10-12

![Context Mapping: relationship between bounded contexts](relation1_updated.png)

## Status

Superceeded by [ADR 16.1](../../Part%202/ADR/ADR_16_1.md)

Superceeded by [ADR 16.2](../../Part%202/ADR/ADR_16_2.md)

Superceeded by [ADR 16.3](../../Part%202/ADR/ADR_16_3.md)

Superceeded by [ADR 16.4](../../Part%202/ADR/ADR_16_4.md)

## Context
In the previous version of the architecture, we established the upstream-downstream relationship between the Job List,
Worker List, and Scheduler services. The Job List and Worker List were upstream entities, while the Scheduler was the
downstream entity, dynamically reacting to updates from both services. The original design involved external workers
that performed different tasks based on job assignments from the Scheduler.

In this updated version, we have refactored the worker design. Instead of relying on additional external workers, for
now we only have a general Worker class from which multiple worker types can be implemented as independent services. As
an example, two new worker services—Worker-Adder and Worker-Joker—have been introduced. These workers handle specific
tasks: the Worker-Adder adds numbers, and the Worker-Joker tells jokes.

## Decision
We decided to remove the **External worker service**. The external workers will be represented in the Auction House or
in the Worker List in the future.
Instead of the **External worker service** a general **Worker Service** has been introduced.
We decided that our **Worker List** represents at the same time an Upstream component to the Scheduler Service and a
Downstream component to the Worker Service.

- The Worker List service holds a collection of Worker entities and relies on them as upstream components. The Worker
  List manages the lifecycle of Worker objects, including adding, retrieving, and updating workers, as well as managing
  their status and input/output data and is therefore a downstream component.
- The Worker service is an upstream entity because different Worker types (Adder, Joker), each represented as a service,
  can evolve independently. Changes in the Worker service may result in consequences in the downstream component (Worker
  List).
- The Worker List class remains an upstream component to the Scheduler because the Scheduler relies on the Worker List
  to perform its task of scheduling.

We decided to change the relationship between **JobList** and **WorkerList** to a partnership because both services are
equally essential for the Scheduler to function. The JobList provides the list of tasks or jobs that need to be
completed, while the WorkerList supplies the available workers and their statuses. The Scheduler relies on both
components, making the two services equally critical and interdependent in this process that creates a partnership
dynamic where both services are co-dependent to ensure successful scheduling.

## Consequences
- The Scheduler service is now not only dependent on the Job List and Worker List services, but the Worker List itself
  also relies on the respective Worker services. Services might be required to wait for new events being published.
- The WorkerList and Worker Service architecture allows new worker types (like Worker-Adder and Worker-Joker) to be
  introduced independently, promoting extensibility without disrupting the Scheduler.
- The partnership between JobList and WorkerList increases service interdependency, meaning failures or delays in one
  could impact the other and potentially disrupt scheduling.