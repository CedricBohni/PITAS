# 18. ADR: Job Status Update

Date: 2024-11-23

## Status

Accepted

## Context

The implementation of the auction house enables the delegation of jobs to external auction houses. To ensure data
consistency for job statuses, we must send job status updates. However, the taskforce-defined communication protocol for
auction houses restricts communication between organizations to only occur through the auction house. Since status
updates are not part of the taskforce’s definition, we cannot receive a job "assigned" or "running" event directly from
an external worker.
Per the project description in Exercise 1, the job list application allows the deletion of a job if its status is not
running. When an external auction house wins the auction for a job, allowing deletion of the job would lead to data
inconsistencies. To address this, we need to modify the handling of job statuses.

## Decision

When a job is delegated to an external auction house, we will immediately set the job status to Running, bypassing the
Assigned status. This ensures that the job cannot be deleted once it has been delegated externally, avoiding
inconsistencies in the job lifecycle.
Additionally, we recommend introducing a new status to handle jobs that were not successfully delegated and therefore
did not find a worker. This status would provide clarity for handling such cases and support better tracking and
decision-making.

## Consequences

To implement this decision, the team must take the following actions:

1. **Update Job Status Logic:** Modify the job status handling in the scheduler to set the status to Running immediately
   when a job is delegated to an external auction house, bypassing the Assigned status.
2. **Introduce a New Job Status:** Add a new status to represent jobs that were not successfully delegated and therefore
   did not find a worker. Ensure this status is supported across all relevant components, including the job list and
   scheduler.
3. **Update Scheduler Implementation:** Adjust the scheduler’s logic to handle these status transitions appropriately
   and document the changes for future reference.


