# 19. ADR: Auction house worker repository

Date: 2024-11-23

## Status

Accepted

## Context

The given implementation of the auction house includes a worker registry that stores all types of existing workers from
the worker list. This registry is used to determine whether an auction can be bid on without needing to query the
scheduler or worker list for the current workers. The worker registry is maintained with add and delete endpoints for
updating worker records. However, the registry currently resides solely in the system’s cache, meaning the data is not
persistently stored and will be lost if the application is rebooted. Ideally our application is in no need for a reboot.
To address this, a decision must be made about whether to incorporate a database into the implementation or find an
alternative solution. A database would introduce redundancies by mirroring the existing worker list and would only
provide the benefit of pre-populating the registry on application startup. However, this approach would create data
consistency, integrity, and fault tolerance issues if updates to the worker list occur during the application’s
downtime, leading to mismatched records.

## Decision

We decided to maintain the worker registry in the system’s cache and enhance it by fetching all current workers from the
worker list upon application startup. This ensures that the registry is populated with up-to-date data without
introducing the overhead of a database. Additionally, updates to the worker list will be propagated through the
scheduler, ensuring the registry remains current. This approach leverages the existing implementation while reducing the
complexity of maintaining separate persistent storage.
An alternative approach—removing the registry and using the "find worker by type" endpoint to check worker
availability—was considered. However, this method is unsuitable for scenarios where rapid responses to external auctions
are required, as it would increase response times and potentially reduce the number of external auctions won. Given the
importance of fast auction handling, we chose to retain and improve the worker registry.

## Consequences

1. **Improved Performance:** Keeping the worker registry in the cache ensures faster response times for external
   auctions, maximizing the likelihood of winning bids.
2. **Reduced Overhead:** By avoiding the use of a database, we eliminate redundancies and simplify the architecture.
3. **Startup Initialization:** Fetching all current workers from the worker list during startup ensures the registry is
   initialized with accurate data.
4. **Continuous Updates:** Updates from the worker list will flow through the scheduler, keeping the worker registry
   synchronized with the latest worker data.
5. **Trade-offs:** The decision to retain the registry in cache sacrifices persistent storage in favor of performance.
   However, this aligns with the primary goal of rapid auction handling.
6. **Future Considerations:** The system may require adjustments if the scale or complexity of the auction house’s
   operations increases, necessitating further optimizations or alternative solutions.
