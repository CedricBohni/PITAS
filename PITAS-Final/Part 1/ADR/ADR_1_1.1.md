# 1. ADR: Architectural Style

Date: 2022-09-26

## Status
Accepted

## Context
A monolithic architectural style is unsuitable for our system due to the need for multiple sets of architectural
characteristics, as outlined in last week’s architecture characteristics worksheet. We are prioritizing data
consistency, integrity, and fault tolerance, along with abstraction, workflow, availability, concurrency, elasticity,
and interoperability. Given our project’s scope, which includes five distinct domains (*Auction House Domain*,
*Scheduler Domain*, *External Worker Domain*, *Worker List Domain*, *Job List Domain*), a single deployable component
would not be sufficient. Instead, a distributed architecture that allows the independent deployment of these five
components would be advantageous.

Those well-defined domains need a clear separation of responsibilities. We have opted for a **service-based**
architecture rather than a **microservices** approach because implementing five consolidated services for each domain
provides greater efficiency and simplicity. While a **microservices architecture** would require numerous independently
managed services, each with its own separate database, our approach allows the usage of a shared database. This
significantly simplifies data management, reduces overhead, and streamlines development and maintenance processes. By
focusing on fewer services, we can enhance operational cohesion and facilitate easier integration, ultimately leading to
a more manageable and efficient system.
Further, a **service-based** architecture inherently provides better testability and allows for more straightforward
management of our implicit cost requirements compared to other architectural styles like a **service-oriented**
approach. While a **service-oriented architecture** has its advantages, we find it to be somewhat outdated for our
current requirements. Our project does not necessitate extensive reuse of components across multiple workflows, making
this style less relevant to our architectural goals.

We have excluded a **microkernel architecture** from consideration due to its inherent complexity and our need for fault
tolerance. In our project, the use of plugins for custom configuration is unnecessary, and the deployment of additional
functionalities is not a primary focus.

We evaluated the possibility of adopting a **space-based architecture**; however, we determined that elasticity and
scalability are not key priorities for our project. Additionally, performance is not a critical concern at this stage,
making this architectural approach less suitable for our needs.

After evaluating several architectural options, we concluded that a **service-based architecture** is more suitable than
an **event-driven architecture** for our system.
While our project incorporates elements of event-driven design, the majority of our processes are expected to operate
synchronously. This synchronous nature of our workflows necessitates a strong emphasis on ACID transactions, which are
critical for maintaining data integrity. In our context, ensuring eventual consistency within the database is crucial,
as it directly impacts the reliability and accuracy of our system's operations. Therefore, a **service-based
architecture**, which allows for tighter control over transactions and data management, aligns more closely with our
project requirements. While we have decided against adopting an **event-driven architecture** as the primary
architectural style, we recognize its potential value within the domains. Thus, we plan to incorporate event-driven
communication and interaction through design patterns like for instance the observer pattern, which will facilitate
subscriptions to upstream components.

## Decision
We will adopt a **service-based architectural style** in our PITAS development project, incorporating design patterns
that facilitate communication through subscription mechanisms to other components.

## Consequences
Consequences of a **service-based architectural style**:

- limitation to 5 services:
  Auction House Domain,
  Scheduler Domain,
  External Worker Domain,
  Worker List Domain,
  Job List Domain
- Use of one shared database that handles transactions for all services
- Synchronization and data consistency of the database must be guaranteed
- affecting further decisions on granularity and relationships between services
