# 27. ADR: PITAS hypermedia overlay

Date: 2024-11-30

## Status

Accepted

## Context

The auction house is integrated in the PITAS ecosystem through the use of hypermedia-driven interaction. These
interactions are made with WebSub and MQTT. The implementation of the discovery of other auction houses via WebSub is
explicitly done with a resource directory. This approach is static and not flexible. We want to implement a crawler that
is able to find relevant business clients in the PITAS ecosystem. In the interoperability taskforce the decision was
made to implement a cycle graph to find other auction houses. Each auction house points to the next three auction
houses. The taskforce provided a list of auction houses that we know which are our next three auction houses.

## Decision

We decided to implement hypermedia overlays that support the informed discovery of auction feeds in the PITAS ecosystem.
In the <Link> Headers the job categories that our auction house provides are saved.
We implement a crawler service which visits a URL of an auction via a Link. There we would get the Links of the auction
house to use them and crawl onto them later. We have breadth first approach instead of a depth first, since we would
risk with a depth first entering a Rabit hole. With breadth first we have a higher chance of finding significant links
first and then we would handle the far away links later. With the approach of saving the next three auction houses
locally allows is a circular crawl and we only find 1 new link after the initial crawl since 2 are the same from the
previous. But we see the benefit regarding fault tolerance, since a link or two can be unavailable in a crawled auction
house but we still would find the next with the third.

## Consequences

For a successful implementation of the crawler, we need to update the current discovery, and our GET/auctions request to
save and return the links of our auction house. We are aware of the consequences of using this crawler approach,
regarding the efficiency of the crawl but the benefit of having a shared standard and finding all necessary auctions
houses with a higher fault tolerance is worth the tradeoff for now. We encourage the Taskforce to rethink a better
performing approach without neglecting the existing fault tolerance.

