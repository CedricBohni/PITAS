# 4. ADR: Context Mapping - Relationship 2

# Scheduler, Auction House

Date: 2022-09-26

![Context Mapping: relationship between bounded contexts](context_mapping.png)

## Status
Accepted

## Context
The Scheduler service acts as an upstream entity to the Auction House. Any modifications in the Scheduler, such as
updates to jobs or workers, need to be taken into account by the Auction House. The Auction House relies on the jobs and
workers provided by the Scheduler to function effectively.

As a downstream entity, the Auction House utilizes the workers and jobs managed by the Scheduler to organize and assign
bids. The Scheduler provides the necessary data about jobs and worker availability, which allows the Auction House to
facilitate the bidding process. Consequently, any changes in the Scheduler’s management of jobs or workers will directly
impact how the Auction House operates, as it depends on this information to ensure accurate bidding and worker
assignment.

This relationship underscores the dependency of the Auction House on the Scheduler, where the Auction House needs to
continuously adapt based on the worker and worker data provided by the upstream Scheduler service.

## Decision
We decide that our Scheduler service is in an relationship with the Auction House service, where the Scheduler is the
*upstream entity* and the Auction House is the *downstream entity*. We decide that we plan on implementing the
relationship using an *Open-Host upstream pattern*.

![Open-Host Upstream pattern](openhost.png)

## Consequences
The Auction House depends on the Scheduler and may be required to wait for new jobs that go into auction.  