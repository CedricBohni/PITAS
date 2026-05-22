# 2. ADR: Granularity

Date: 2022-09-26

## Status
Accepted

## Context
In our project, we have recognized the importance of determining the appropriate granularity regarding independently
deployable components. We have carefully weighed the arguments for splitting functionalities into separate services
against those for combining related functionalities within a single service.
This analysis will guide our decisions on service boundaries and responsibilities.

***Disintegrators***

- **Service Functionality**:
  We aim to adhere to the single responsibility principle by splitting functionalities into distinct domains, for
  instance the management of jobs and the worker assignment should be split into Job List, Auction House, and External
  Worker domains.
  Combining worker management and worker management within the same domain would create too many unrelated
  responsibilities.
  Specifically the Job List and External Worker domains should be separated to prevent overlapping functionalities
  related to worker changes and worker management.
  The Auction House domain, which is responsible for bidding, must remain unrelated to internal worker assignments to
  ensure clarity and focus in functionality.


- **Data Security**: The Auction House domain handles external transactions and personal data. It is crucial to protect
  the data of internal workers, necessitating a clear boundary to maintain data security.


- **Fault Tolerance**: Downtime in the Auction House domain should not impact internal processes or management,
  reinforcing the need for separation between these components.

***Integrators***

- **Database Transactions**:
  The Scheduler Domain integrates various functionalities related to worker routing and worker availability. The
  consistency in database transactions is crucial to ensure that multiple updates and relationships among components are
  accurately represented and frequently updated. All functionalities related to scheduling should therefore be combined
  in one component.


- **Data Relationship & Coupling**: The interactions between scheduling and internal worker searches are closely
  related, justifying their representation within the same Scheduling domain for cohesive integration.

## Decision
We decide on medium granularity based on our five defined services and the aforementioned integrators and disintegrators
at play. Each service will have a clear focus, allowing for modular development while maintaining necessary interactions
between services.

## Consequences
The consequences of adopting a medium granularity approach include:

- **Modularity**: We must adhere to the outlined structure of the defined services in our software development efforts,
  ensuring that each service maintains its dedicated functionality.
- **Communication and Interaction**: We will implement robust communication strategies for interactions with the
  database, ensuring adherence to ACID principles for multiple service instances. This includes careful management of
  database transactions to maintain data integrity and consistency across the system.
