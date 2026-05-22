# 39. ADR: Deleting Jobs

Date: 2024-12-21

## Status

Accepted

## Context

We currently have an established Job List, Worker List, Scheduler, and Auction House. However, there is no capability to
delete jobs once they are created. To address this limitation, we must carefully analyze the states of the system where
job deletion would be permissible. Based on stakeholder interviews, jobs should not be deleted if they are running or
completed. This ensures that we maintain a history of completed jobs and avoid disrupting the execution of active jobs.
Therefore, deletion should only be allowed when the job is in an "open," "unassigned," or "assigned" state.
If the job is eligible for deletion, we must verify that it is not currently part of an ongoing auction. Handling this
requires checking the state of the job across all relevant services and acting accordingly. This introduces significant
data consistency challenges. For example, if the Scheduler deletes a job, but the Auction House subsequently sends a
winner event that transitions the job to a "running" state, this will necessitate rolling back the deletion to maintain
consistency.
Data consistency issues could be mitigated if the job database were implemented as its own service, as proposed
in [ADR 36: Job-Lis database as own Service](ADR_36.md), providing a single source of truth for all services. Attempting to handle job deletion within the existing
architecture would lead to redundant implementations that would ultimately be overwritten during future architectural
changes. Consequently, it is not deemed beneficial to implement this feature currently.

## Decision

We have decided not to implement the job deletion feature in the current architecture. While this decision limits
functionality, it avoids introducing unnecessary complexity and redundant solutions. The ideal implementation of job
deletion would require an overhaul of the system architecture, particularly adopting the single-source-of-truth model
for the job database as outlined in [ADR 36: Job-Lis database as own Service](ADR_36.md). Until such changes are made, job deletion will not be supported
programmatically.

## Consequences

The primary consequence of this decision is that jobs cannot be deleted through the system, and deletion can only be
performed via direct interaction with the database. This practice is discouraged to prevent inconsistencies and
potential disruptions in the system. We recommend careful handling when adding new jobs to minimize the need for
deletion. Stakeholders must be aware that the absence of a deletion feature reflects the current limitations of the
system architecture and that a more robust solution will only be feasible following major architectural changes.
This approach acknowledges the existing limitations while ensuring data consistency and system stability in the short
term, preparing for a more sustainable solution in the future.


