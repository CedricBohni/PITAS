# 14. ADR - Asynchronous Task Handling

Date: 2024-10-12

## Status

Accepted

## Context
Currently, long-running tasks are handled synchronously. This means that events are processed sequentially, resulting in
the user receiving feedback only after the entire process job assignment, job execution, and job
completion has finished.

## Decision
To provide faster feedback to users, we will introduce asynchronous task handling. This change will allow users to
receive immediate responses while the tasks continue processing in the background.

## Consequences
Asynchronous task handling will be implemented in the worker-pool service. The service's `/startworker/` REST endpoint
will initiate a worker, return an immediate response to the scheduler service, and continue processing the task in the
background. During this time, the worker-pool service will continuously send status updates to the scheduler service
until the task is complete. Once the worker finishes processing, the final response will be sent back to the scheduler
service.
