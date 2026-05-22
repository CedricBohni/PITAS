# 22. ADR: Auction house HTTP endpoints

Date: 2024-11-23

## Status

Accepted

## Context

For the implementation of the auction house, we require well-defined API endpoints to ensure stable and standardized
communication with other auction houses. Our existing auction house implementation includes custom-developed endpoints.
However, with the introduction of the Taskforce-defined communication standard, we must incorporate this standard into
our current implementation.
The Taskforce-defined standard unifies communication protocols between auction houses and enables seamless auction and
bidding processes. Adopting this standard offers significant benefits, including facilitating consistent and reliable
exchanges between auction houses. Nonetheless, there are tradeoffs associated with this adoption, which we aim to
address in our implementation.

## Decision

We decided to conform to the Taskforce-defined communication standard by adapting our existing endpoints and JSON
representations to align with the standard. This decision ensures compatibility with other auction houses and leverages
the benefits of unified communication. The standard simplifies job publication but excludes details such as credit
amounts for bids, restricting bidding to the maximum bid and limiting sophisticated strategies. Additionally, bid
placement does not allow for specifying custom credit amounts, which further constrains flexibility. Winner publication
involves sending the full job content rather than just a reference to retrieve it from the job list. While this avoids
direct communication with the job list, it ensures all interactions remain strictly between auction houses, mitigating
risks like data inconsistencies and misuse. Adapting to the standard requires updating existing endpoints and data
formats, introducing development overhead but ultimately enabling seamless interoperability with other auction houses.

## Consequences

Conforming to the standard enables seamless and reliable communication with other auction houses, ensuring improved
interoperability. However, the inability to use sophisticated bidding mechanisms, such as lower-than-maximum bids,
restricts optimization in auction processes, and the lack of flexibility limits customization while maintaining
consistency in external communication. Modifying existing endpoints and JSON representations to align with the standard
introduces development overhead but enhances data integrity by restricting communication solely to auction houses,
mitigating potential misuse and ensuring fault tolerance. Further considerations should be made for future enhancements
to the standard, such as supporting credit amounts in bids or more efficient job content sharing, which will be crucial.
Additionally, regular validation of the integration will ensure ongoing compliance and address any changes in the
Taskforce standard. By adhering to the Taskforce-defined standard, we align our auction house implementation with
industry practices, enhancing interoperability while addressing the limitations through careful design and process
adjustments.

