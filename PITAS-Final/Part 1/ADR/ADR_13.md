# 13. ADR - Worker Execution Responsibility

Date: 2024-10-19

## Status
Accepted

## Context
A service needs to take responsibility for the execution of a specific worker.

## Decision
We decide that the execution of the worker will be implemented in the worker-pool but triggered by an event from the
scheduler (workerAssignEvent), which arrives as a command in the worker-pool, upon which the execution is started. This
provides the possibility to easily adapt and extend the worker execution, if ever necessary in the future, because of
the clear separation between scheduler and worker-pool. We also decide that the scheduler is responsible for the
assignment of workers and the communication to other services.

## Consequences
The current state is always reflected in the worker-pool database. However, the scheduler needs to be informed of events
regarding the worker execution to ensure eventual consistency.  
