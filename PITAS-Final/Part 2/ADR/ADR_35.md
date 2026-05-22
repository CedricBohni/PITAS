# 35. ADR: Worker database as own Service

Date: 2024-12-14

## Status

Accepted

## Context

The current architecture of the application involves each service maintaining its own database. For instance, the
scheduler's database includes a table that maps jobs to the workers assigned to them. This mapping table, however, is
redundant because it replicates information already contained in the jobs list and the worker list. Similarly, in the
auction house, there exists a worker registry stored in the application's cache. This registry is also redundant, as the
same information is maintained by the worker list service.
![Architecture](ADR%20Images/ADR%2035_1.png)

## Decision

To address these inefficiencies, we decided to implement a dedicated service responsible for managing a centralized
worker database. This service would maintain the records of all available workers, including their status, input and
output data, service URLs, and names. By centralizing worker-related information, this architectural change would
significantly enhance the PITAS application in several ways. <br>
One of the most substantial improvements is the elimination of redundant data, which will enhance data integrity across
services. Additionally, the auction house would no longer need to request information about available workers from the
scheduler. With a shared worker database, the auction house would already have access to up-to-date worker information,
reducing request times and improving system efficiency. Furthermore, the centralized database would remove the need to
update the auction house's worker registry whenever a worker's status changes, or a worker becomes unavailable. <br>
However, this approach does come with some trade-offs. A shared database introduces a single point of failure, which
slightly compromises fault tolerance. If the service managing the centralized database experiences downtime, no other
service can recover the lost data. Despite this drawback, the advantages of data consistency, reduced redundancy, and
faster request handling outweigh the potential disadvantages in the context of the PITAS application.
![Architecture](ADR%20Images/ADR%2035_2.png)

## Consequences

Because of this decision, a new service must be created to manage the centralized database. This service will be hosted
in a separate container to ensure isolation and scalability. While this implementation promises significant
improvements, time constraints make it impractical to execute within the scope of the current module. Therefore, this
change will not be implemented at this stage.

