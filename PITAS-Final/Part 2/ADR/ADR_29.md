# 29. ADR: Worker decoupling for MiroCard

Date: 2024-12-08

## Status

Accepted

## Context

The PITAS application is an integral part of the broader PITAS ecosystem, designed to autonomously perform jobs for
external organizations. Within this system, the auction house functionality enables autonomous bidding on open job
auctions that align with the skills of available workers. For a successful bid, the job type must match the capabilities
of one or more workers in the system.
To increase revenue, we plan to expand the pool of available workers. During this process, we identified an emerging
interest from organizations in accessing humidity and temperature data. Fortunately, the PITAS hypermedia environment
already includes MiroCard sensors, which utilize W3C Web of Things (WoT) Thing Descriptions (TDs). These sensors are
indexed and stored in a list by an integrated search engine, enabling discovery via SPARQL queries through its endpoint.
Additionally, sensor data can be retrieved through their CoAP API.
Currently, the PITAS application includes three workers:

1. **Joker:** Returns a joke based on a given category.
2. **Adder:** Adds two integer numbers.
3. **CherryBot:** Interacts with UFACTORY xArm7 robots.

## Decision

We have decided to implement a new worker capable of retrieving sensor data from MiroCard devices. This worker will
leverage the W3C WoT Thing Descriptions provided by the MiroCard sensors. To implement this functionality, we will use
the wot-td-java library recommended by the course TAs. This decision aligns with the conclusion from [ADR 28: Worker decoupling and WoT library for CherryBot](ADR_28.md), which
identified this library as the most suitable choice for developing a decoupled worker within the PITAS architecture.

## Consequences

1. **Implementation of a New Worker Service:**
   A dedicated service will be developed to support the interaction with the MiroCard.
2. **Functionality to Discover Available MiroCard servers:**
   The system will include a mechanism to query and identify available MiroCard servers from the existing list using
   SPARQL.
3. **Dynamic Interaction Based on TDs:**
   The worker will utilize the Thing Descriptions to interact with sensors dynamically, eliminating the need for
   hardcoded requests.
4. **Architecture of PITAS does not change:**
   It is just a new worker therefore no adjustment on other services is required

