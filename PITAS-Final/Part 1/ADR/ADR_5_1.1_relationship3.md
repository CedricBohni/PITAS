# 5. ADR: Context Mapping - Relationship 3

# Auction House, External Worker

Date: 2022-09-26

![Context Mapping: relationship between bounded contexts](context_mapping.png)

## Status
Accepted

## Context
The Auction House serves as the upstream entity to the External Worker service. The External Worker service is dependent
on the Auction House for worker assignments and cannot operate independently without receiving instructions from it. The
Auction House provides the necessary jobs that the External Workers will fulfill, making it crucial for the External
Worker service to continuously adapt to the incoming jobs and bidding outcomes.

As a downstream entity, the External Worker service relies on the Auction House to supply worker instructions. The
workers receive their tasks directly from the Auction House, which assigns jobs based on bids or available work.
Therefore, any changes in the worker allocation or worker assignments by the Auction House directly impact the External
Worker service’s ability to perform its tasks, as it depends on this data for its operations.

## Decision
We decide that our Auction House service is in an relationship with the External Worker service, where the Auction House
is the *upstream entity* and the External Worker service is the *downstream entity*. We decide that we plan on
implementing the relationship using an *event-publisher upstream pattern*.

![Event-Publisher Upstream pattern](eventpublisher.png)

## Consequences
The External Worker service depends on the Auction House service and may be required to wait for new auctions or to
receive information about the current worker the worker is staffed on.  