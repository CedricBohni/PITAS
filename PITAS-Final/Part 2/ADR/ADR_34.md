# 34. ADR: MQTT for internal communication

Date: 2024-12-14

## Status

Accepted

## Context

In the current state of the application all communication is run via the scheduler. This not just limits networkflow but
also creates a single point of failure for the communication between job list and worker list. To reduce this risk a
more event-based approach between the scheduler, worker pool and job list via MQTT is considered to allow status updates
of the job list from the worker pool while the scheduler is down and to minimize the need for the scheduler to be a
relay for the communication between the two services.

## Decision

We decided that the integration of MQTT into the internal communication between the services would be a wise choice, but
time limitations prevent the implementation of such an approach. There for the implementation of this is postponed. Not
only do we allow reduce the necessity of the scheduler as a communication relay between the two services, but we also
allow the easy extendibility of extra services. Potential scenarios like having two job lists or an additional worker
pool service would allow them to be easily embedded into our system. This benefit can also be used for the issue
mentioned in [ADR 33: Direct Communication between external auction house and Worker Pool](ADR_33.md), where communication with external services is handled. External worker pools would publish their
job status to the MQTT queue where our job list would be able to keep track of the status of the job when it is handled
externally. The biggest concern regarding the implementation with MQTT is the time needed at the current state of the
application. The entire internal communications would have to be redone and with the need for a stable version by the
project's deadline it does not seem feasible to approach this challenge.

## Consequences

With the choice to implement MQTT internally we would improve our scalability, fault tolerance and efficiency
significantly. We are aware that with the choice to further postpone we run into the possibility of creating a larger
workload for the integration of MQTT in the future. New implementations that are currently in the making would have to
be adapted as well. Sadly, we see the time constraint regarding the deadline and the necessity for a stable version as
too significant.

