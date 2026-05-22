# 31. ADR: Asynchronous crawling

Date: 2024-12-08

## Status

Accepted

## Context

In WebSub mode, the auction house has implemented a crawling service to identify potentially interested customers. The
crawler can be initialized using either a seed URL or the three locally saved links connected to our system. Further
details on this process are documented in [ADR 27: PITAS hypermedia overlay](ADR_27.md).
The crawling service operates by traversing two rings to discover additional auction houses. This two-ring approach is
necessary because we need to identify auction houses that serve both of our primary categories: computation and
information. Currently, this process is executed sequentially and takes approximately 4 minutes to complete within the
existing PITAS hypermedia ecosystem.

## Decision

We have decided to make the crawling process for the two categories asynchronous. This decision is driven by the
requirement for the PITAS application to perform this crawling operation after every restart to discover and subscribe
to relevant auction houses. Completing the crawling process as quickly as possible is crucial for minimizing system
downtime.
While asynchronous crawling will require additional resources, the improved efficiency and reduced completion time
justify this trade-off.

## Consequences

The crawling method will be implemented asynchronously using the @Async annotation provided by Spring Boot. To enable
compatibility of @Scheduled and @Async some minor refactoring of the existing implementation of the crawler is needed.

