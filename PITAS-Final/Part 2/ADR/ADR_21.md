# 21. ADR: UUIDs

Date: 2024-11-23

## Status

Accepted

## Context

With the auction house available, the final application for the project is now implementable. Currently, the UUIDs for
jobs and schedulers uniquely represent entries in their respective domains. The initial auction house system would
extend this UUID approach to encompass the auction house as well. However, we observed that the auction house or
scheduler would need to store reference IDs for jobs, schedulers, and auctions. This design was deemed overly complex
and inefficient.
Each job is associated with only one scheduler, and optionally, if executed externally, an additional auction reference.
Viewing this as a unified workflow, we propose assigning a single UUID at job creation, which will be used consistently
across the scheduler and auction house. This approach simplifies cross-domain references and minimizes the values each
domain entity must store.
Additionally, we considered scenarios where a job fails to find a worker and retries later. In such cases, the job would
reuse the same scheduler and auction references, maintaining consistency across retries.

## Decision

We decided to implement a unified UUID for workflows, with the following actions:

1. **UUID Assignment at Job Creation:** Generate a UUID upon job creation to be used across the scheduler, job list, and
   auction house.
2. **Simplified References:** Replace individual domain-specific references with the unified UUID, reducing the need to
   store multiple values in the scheduler and auction house.
3. **Reuse of UUIDs:** Ensure that jobs retain the same UUID and associated references for retries, preserving workflow
   continuity.
4. **Minimal Changes to Existing Systems:** Modify the scheduler’s initialization process to incorporate the unified
   UUID and extend the auction house to handle this functionality.

## Consequences

With this decision we are aware of the following consequences:

1. **Streamlined Workflow Management:** A unified UUID creates a direct, consistent reference across all domains,
   simplifying data management.
2. **Reduced Storage Requirements:** Domains like the scheduler and auction house no longer need to store separate
   reference IDs for jobs, schedulers, and auctions.
3. **Improved Retry Handling:** Reusing the same UUID for retries ensures seamless integration and avoids duplication of
   workflow references.
4. **Development Effort:** Modifications to the scheduler’s initialization and the auction house’s functionality are
   required, but these changes are incremental and align with the existing architecture.

