# 17. ADR: Auction house database

Date: 2024-11-23

## Status

Accepted

## Context

The current implementation of the auction house service includes an auction registry that stores all created auctions.
At present, this registry resides solely in the system's cache, meaning the data is not persistently stored and will be
lost if the application is rebooted. To address this, a decision must be made about whether to incorporate a database
into the implementation.
Using a database would provide several benefits, including data consistency, integrity, and fault tolerance. In the long
term, there are clear advantages to implementing a database for storing auctions. However, the primary constraint for
this project is time. Integrating a database is a complex and time-consuming task, and immediate implementation is not
feasible given the current timeline.
Currently, our application operates under the assumption that reboots will not occur, and critical data of the
internally executed jobs are already persistently stored within the scheduler.

## Decision

We decided to postpone the implementation of a database for the auction registry. While this is a significant drawback
regarding data consistency, integrity, and fault tolerance, the time required for the database integration is not
feasible at this stage of the project. The auction registry will continue to reside in the system's cache. Regarding
data consistency we only risk losing the communication and data between other auction houses and ours. Important data
such as internally processed job outputs are already persistently stored in the scheduler’s existing storage mechanisms.
This decision allows us to focus on delivering the current project within the constraints of the timeline while
acknowledging the eventual necessity of a database for auctions in future iterations.

## Consequences

With this decision we will reduce the workload for integrating and fully implementing a functional auction house.
Nevertheless, we are aware of the signific trade-offs we face, regarding the reboot of our application and loss of data
consistency, integrity and fault tolerance. Therefore, our application will behave as a stateless service after a
restart, due to no knowledge of the state before the shutdown.
