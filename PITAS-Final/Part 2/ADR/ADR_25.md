# 25. ADR: Event-Based Interaction with MQTT for Decentralized PITAS Marketplace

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
At the moment we already have an implementation to support an open and decentralized PITAS marketplace. In Superceeds [ADR 24: Event-Based Interaction with WebSub for Decentralized PITAS Marketplace](ADR_24.md) we decided to use WebSub to use the advantages of a decentralized message broker. WebSub is an open and
scalable protocol. In the context of the PITAS application, we should consider some alternatives.


## Decision

We decided to add an implementation of an event-based approach using MQTT due to its lightweight nature compared to
WebSub. The interfaces for this protocol are defined by the PITAS interoperability task force. Furthermore, we opted to
use the public MQTT broker provided by HiveMQ, which facilitates communication within the PITAS marketplace.
Instead of replacing WebSub, we introduce a new application profile called "mqtt". This approach enables us to evaluate
the advantages and disadvantages of both protocols within the context of the PITAS application at a later stage.

## Consequences

Unlike WebSub, MQTT does not follow a request/response pattern but operates via message-oriented interactions between
services. This fundamental difference necessitates more substantial architectural adjustments compared to WebSub's
implementation.
The first step in this implementation is to create an adapter that can subscribe to feeds on an MQTT broker—in this
case, HiveMQ. This will be achieved through a new Spring Boot profile. To effectively manage the subscribed topics, we
will develop an event dispatcher that processes these topics via registered event listeners.
To enable message-oriented communication with other auction houses, we will implement both inbound and outbound adapters
using MQTT event listeners. These new adapters will replace the existing HTTP adapters when the "mqtt"-profile is
activated.


