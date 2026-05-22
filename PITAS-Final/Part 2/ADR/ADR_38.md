# 38. ADR: Unassigned Jobs

Date: 2024-12-21

## Status

Accepted

## Context

Currently, jobs can be assigned to workers either internally or delegated to an external organization through an
auction. If no organization is willing or able to bid on the auction, the job remains unassigned. This creates a
significant challenge:
Without any bids, no winner is designated, leaving the job unresolved. Re-running the auction indefinitely until an
external bid is received would generate substantial network traffic between auction houses and does not effectively
address the problem. This approach also fails to account for situations where a new internal worker becomes available
and could handle the job.
To better handle unassigned jobs, a solution is required that minimizes network traffic, improves monitoring, and
considers the dynamic availability of internal resources.

## Decision

We have decided to introduce a new job status, UNASSIGNED, to explicitly represent jobs that have not been taken by
either an internal worker or an external organization. This approach is motivated by the need to better manage
unassigned jobs, reduce network traffic, and consider dynamic changes in resource availability. Adding the UNASSIGNED
status provides clear visibility into jobs awaiting assignment. A periodic rerun of unassigned jobs will be implemented
to check for newly available internal workers and to reinitiate the auction process at defined intervals if necessary.
The existing status update process will be extended to include UNASSIGNED, and all relevant services will be updated to
process this status. Services will handle the new status a better oversight of the unassigned jobs.
The positive outcomes of this approach include a significant reduction in network traffic, as re-running the assignment
process at scheduled intervals rather than continuously re-auctioning reduces the interaction between auction houses. It
also improves monitoring by introducing a clear UNASSIGNED status, which provides better visibility into the state of
jobs and enhances job lifecycle management. Periodic reassignment allows for better utilization of dynamic resources, as
the availability of new internal workers is considered. Furthermore, this design is more scalable as it decouples job
assignment retries from immediate network-intensive auctioning.
However, this approach also introduces trade-offs. Scheduled reassignment may delay the resolution of unassigned jobs
compared to an immediate retry mechanism. Extending the status pipeline and updating dependent services increases
implementation complexity.

## Consequences

Implementation of this decision requires defining appropriate intervals for the scheduled reassignment routine based on
system needs and traffic constraints. It is essential to ensure that the new status integrates seamlessly with existing
job lifecycle and status systems. By adopting this approach, we create a more efficient and maintainable system for
handling unassigned jobs while accommodating both internal and external resource dynamics.

