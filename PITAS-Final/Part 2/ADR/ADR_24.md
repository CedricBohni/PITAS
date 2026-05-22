# 24. ADR: Event-Based Interaction with WebSub for Decentralized PITAS Marketplace

Date: 2024-11-27

## Status

Accepted


## Context

At this stage, the auction house utilizes HTTP-based communication to interact with other auction houses. The
interaction involves specifying a hardcoded URL for an external auction house. The auction house is also integrated into
the PITAS application and communicates with its internal services exclusively via the scheduler, following a uniform
HTTP-based interaction pattern.
Our goal is to transform the PITAS marketplace into an open and decentralized platform, consisting of multiple auction
houses from different organizations. All auction houses will utilize a uniform interface defined by the PITAS
Interoperability Task Force. This interface ensures consistent interaction across all participants in the marketplace.



## Decision

The decision has been made to adopt an event-driven interaction model utilizing the WebSub protocol. WebSub facilitates
scalable and efficient communication, enabling auction houses to monitor resources and exchange notifications seamlessly
across the Web. Notifications will be disseminated through publicly accessible WebSub hubs, specifically leveraging
Google WebSub Hub and Switchboard.
To foster decentralized communication, the system will integrate with a directory service that provides an API
description for discovering and subscribing to relevant auction houses within the marketplace. While acknowledging that
the directory introduces a single point of failure, which challenges the fully decentralized nature of the PITAS
environment, it remains the most practical solution to enable the PITAS application to operate within an open and
decentralized ecosystem.
Furthermore, the existing HTTP-based infrastructure—including handlers, adapters, and ports—will be repurposed to ensure
an efficient and seamless implementation. This approach maintains consistency with the previous design architecture,
reduces development overhead, and expedites the transition to the new interaction model.

## Consequences

To fulfill this decision, we will integrate a WebController into the existing hexagonal architecture of the auction
house implementation. To enable the distribution of notifications to WebSub Hubs, a "Subscribe to Feed" use case will be
introduced. This use case manages subscriptions to relevant topics on the provided WebSub Hubs.
In addition to the outgoing adapter for handling subscriptions, we will develop outgoing adapters to publish
notifications to WebSub Hubs. These adapters will be responsible for disseminating information, such as when an auction
starts in our auction house.

Reused adapters of HTTP are:
In

- Listener for bids from other auction houses
- Listener for results of external completed jobs
- Listener for wining announcement if we won an external auction
- Adapter to add new workers to the auction house

Out

- Send results of a job completed by us to the external auction house
- Send winning announcement to external action house

This decision affects only the communication between the auction house and external auction houses. No changes will be
made to the internal communication within the PITAS application, ensuring the stability of existing operations. 


