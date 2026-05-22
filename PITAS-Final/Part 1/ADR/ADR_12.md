# 12. ADR - Communication between Worker and Scheduler during Worker Assignment

Date: 2024-10-19

## Status
Accepted

## Context
We had to make a decision on how to implement the assignment of workers, which is a task that bears consequences for
several services and there is communication required to facilitate the assignment.

## Decision
We have decided on the following sequence: The scheduler starts by calling upon the worker-pool service to retrieve a
matching worker. The main task of finding a matching worker is conducted by the worker-pool, which returns the worker
over a query to the scheduler in the case of a successful retrieval. The scheduler is then responsible for the
distribution and communication of the assignment to the other services, such as job-list. This approach bears several
advantages: Firstly, the current status and new inputs and outputs are saved by the scheduler in the schedulers own
database to ensure eventual consistency. Secondly, the implementation of the actual assignment can easily be exchanged
within the Worker-pool service without affecting any other services as the query to the scheduler remains the same.

## Consequences
The scheduler has direct access to the current assignment data, since it lies in its own database. The overhead of
http-requests is minimized, as only one worker is sent to the scheduler. As mentioned above, the adaptability of the
worker assignment is straightforward and easy, as all changes can be implemented directly in the worker-pool without
directly affecting the other services, due to the strict separation of functionalities.   
