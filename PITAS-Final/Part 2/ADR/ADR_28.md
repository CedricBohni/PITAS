# 28. ADR: Worker decoupling and WoT library for CherryBot

Date: 2024-12-08

## Status

Accepted

## Context

The PITAS application is part of the broader PITAS ecosystem and is designed to autonomously perform jobs for other
organizations. Within this system, the auction house functionality autonomously bids on open job auctions that align
with the skills of our available workers. To bid successfully, the job type must match the capabilities of one of our
workers.
To enhance our income stream, we plan to expand the pool of available workers. During this process, we identified an
emerging interest from some organizations in robotic jobs involving UFACTORY xArm7 Robots. These robots utilize W3C WoT
Thing Descriptions (TDs) and operate within the PITAS hypermedia environment. As these robots are already indexed and
stored in a list by a provided search engine, they can be queried using SPARQL requests through the search engine
endpoint.

## Decision

We have decided to implement a new worker capable of interacting with the UFACTORY xArm7 Robot. This implementation will
be designed to operate independently of the physical device, leveraging the W3C WoT Thing Descriptions provided for
these robots. This approach ensures flexibility and adaptability, allowing the worker to handle changes in the TD
without requiring hardcoded solutions.
Additionally, we will use the wot-td-java library to interact with the W3C WoT Thing Descriptions. This library was
recommended and provided by the course TAs, making it a practical and reliable choice for this implementation.

## Consequences

1. **Implementation of a New Worker Service**
   A dedicated service will be developed to support the interaction with UFACTORY xArm7 Robots.
2. **Functionality to Discover Available Robots**
   The system will include a mechanism to query and identify available robots from the existing list using SPARQL.
3. **Dynamic Interaction Based on TDs**
   The worker will utilize the Thing Descriptions to interact with robots dynamically, eliminating the need for
   hardcoded requests.
4. **Architecture of PITAS does not change**
   It is just a new worker therefore no adjustment on other services is required


