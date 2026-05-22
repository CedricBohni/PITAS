# 3. ADR: Context Mapping - Relationship 1

# Scheduler, Worker List, Job List

Date: 2022-09-26

![Context Mapping: relationship between bounded contexts](context_mapping.png)

## Status
Accepted

## Context
The Scheduler service plays a downstream role in relation to both the Job List and Worker List services. When the Job
List is modified, the Scheduler must adapt to any new properties or changes in the jobs, as it is responsible for
assigning workers to these jobs. Similarly, when the Worker List is updated—reflecting new capabilities or availability
of workers—the Scheduler needs to adjust its assignments accordingly.

Since the Scheduler's workflow is deeply dependent on both the Job List and Worker List domains, it reacts to changes in
these upstream entities. Specifically, the Scheduler relies on the workers created and managed within the Worker List
domain to assign them to tasks in the Job List domain. As such, modifications in either of these upstream components
directly impact how the Scheduler orchestrates worker assignments, making it essential for the Scheduler to remain
responsive to these changes in real time.

This interaction highlights the upstream-downstream relationship between the services, where the Scheduler adapts
dynamically based on the modifications that occur in the Job List and Worker List domains, ensuring efficient and
accurate task assignment within the system.

## Decision
We decide that our **Scheduler service** is in an relationship with the **Job List** and **Worker List services**, where
Job List and Worker List Services are *upstream entities* and the Scheduler is the *downstream entity*. We decide that
we plan on implementing the relationship using an *event-publisher upstream pattern*.

![Event-Publisher Upstream pattern](eventpublisher.png)

## Consequences
The Scheduler service is dependent on the Job List service and the worker service and therefore may be required to wait
for new events being published. This dependency must be taken into account in future workflow design and implementation
decisions within the system.