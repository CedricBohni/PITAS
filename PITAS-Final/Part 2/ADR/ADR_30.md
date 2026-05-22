# 30. ADR: Scheduled discovery/crawling

Date: 2024-12-08

## Status

Accepted

## Context

In the WebSub mode, the auction house has implemented a crawling service to identify potentially interested customers.
This crawler can be initialized with either a seed URL or the next locally saved auction house links. Details of this
process are outlined in [ADR 27: PITAS hypermedia overlay](ADR_27.md).
Since new auction houses can enter the PITAS hypermedia ecosystem or existing auction houses may update their areas of
interest, maintaining an accurate and up-to-date list of potential customers is critical for ensuring effective outreach
and collaboration. Without regular updates, the list could quickly become outdated, leading to missed auctions.

## Decision

To address this need, we decided to implement a scheduled function to rerun the crawl every 20 minutes. This decision is
driven by the simplicity of implementation and the notable improvement in the accuracy of our customer list. While there
are potential downsides, such as increased load on our resources or those of other auction houses, these can be
mitigated with proper rate-limiting and efficient crawling strategies.

## Consequences

We will implement the scheduled crawling functionality using Spring Boot’s @Scheduled annotation with a fixed delay of
20 minutes. This approach ensures that the crawling process is automated and consistent, reducing the need for manual
intervention and helping us stay up-to-date with changes in the ecosystem. Additional considerations, such as logging,
error handling, and performance monitoring, will be incorporated to ensure the process runs smoothly and does not
negatively impact system performance.

