# 32. ADR: Hardware limitations

Date: 2024-12-08

## Status

Accepted

## Context

The current implementation of the PITAS application hosts 13 different services on a single SWITCH engine VM. These
services include:

1. Auction House
2. Job List
3. Scheduler
4. Worker Pool
5. Worker Joker
6. Worker Adder
7. Worker CherryBot
8. Worker – MiroGate
9. App Service
10. DockerUI – Monitoring Service
11. MongoDB
12. MongoDB Admin
13. Proxy Service

At present, the VM is configured with:

- 2 GB RAM
- 2 CPUs
  These services collectively push the VM to its resource limits.

## Decision

We have decided to enhance the VM’s resources to ensure smooth operation of all services. We recognize that this will
increase costs, but maintaining uptime is critical to sustaining our revenue stream. An alternative approach would be to
reduce the stress on the VM by optimizing existing processes and reducing the frequency of scheduled tasks. But this
approach will require a high time investment to filter and improve the existing workflow. Due to time constraints this
is not a feasible option, and we deemed the scheduled rate of 20 minutes as appropriate, which we therefore do not want
to reduce.

## Consequences

Adjust the VM configuration to:

- 16Gb RAM
- 8CPUs

Optimization of the workflow and network traffic should be handled in the future if the application plans to stay active
in the long run.

