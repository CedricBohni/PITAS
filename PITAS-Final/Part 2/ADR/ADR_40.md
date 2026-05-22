# 40. ADR: Delete Worker

Date: 2024-12-21

## Status

Accepted

## Context

We currently have an established Job List, Worker List, Scheduler, and Auction House. However, there is no capability to
delete workers once they are added to the worker list. Worker deletion is essential to maintain an accurate and
up-to-date worker list for assigning jobs to available workers. If a worker's endpoint is no longer available, the
system will still attempt to assign jobs to it, resulting in errors and inefficiencies. Therefore, it is crucial to
enable the deletion of workers under specific conditions.
For a successful deletion, it is critical to ensure that the Auction House is informed of the worker's deletion and that
no jobs are currently assigned to or running on the worker. A deletion process should check the worker's current state
while informing other services about the deletion to prevent new assignments to this worker. Once the worker completes
its last jobs, it can be safely removed from the worker pool. This inter-service communication will be facilitated by
emitting an event to notify other services of the worker's deletion.

## Decision

We have decided to implement a worker deletion process that includes emitting a delete event to inform all relevant
services of the worker's removal. This approach ensures data consistency and availability of the worker service while
reducing fault tolerance issues. When a worker is marked for deletion, all services will stop assigning jobs to the
worker, and it will only be removed from the system after completing any ongoing jobs. If the deletion fails for any
reason, such as an issue in the worker pool, other services may already have processed the delete event and removed the
worker from their lists. To handle this case, we will emit an add event with the same worker parameters to re-establish
data consistency across all services. A new deletion attempt can then be made once the system returns to a consistent
state.

## Consequences

This decision ensures that the worker deletion process is robust and maintains data consistency across all services. By
using events to notify other services, we prevent new assignments to the worker while ongoing jobs are completed. This
approach also reduces errors caused by outdated worker endpoints.
However, this approach introduces additional complexity, as rollback mechanisms must be implemented to handle cases
where the worker deletion fails. Emitting an add event to restore the worker after a failed deletion ensures consistency
but increases the overhead in error handling. Services must be designed to handle these rollback scenarios gracefully.
Overall, this solution provides a consistent and reliable method for managing worker deletions, ensuring that the worker
list remains accurate and that jobs are assigned only to available and functional workers.


