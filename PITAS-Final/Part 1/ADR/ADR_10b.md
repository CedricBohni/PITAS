# 10b. ADR - Dynamic Quantum Coupling Coordination

Date: 2024-10-19

## Status
Accepted

## Context
We need to analyze how we conduct coordination within the architecture of our project.

## Decision
The scheduler constitutes a natural orchestrator in our software architecture, meaning that we employ an orchestration
coordination pattern. While this introduces lower responsiveness, fault tolerance and scalability and increases the
coupling of the different services, we focus on the centralized workflow that also offers us the opportunity to manage
the eventual consistency over the scheduler service as outlined in ADR 10b. In addition to that, the improved error
handling and recoverability are important to us as they increase the resilience of our architecture. Lastly, the
straightforward state management of with the scheduler as orchestrator was relatively easy for us to implement and
matched our current resources in terms of time and manpower.

## Consequences
No major architecture changes were necessary, as the scheduler constitutes a natural orchestrator, which will most
likely remain this way in the future. However, we needed to resolve the partnership of the worker list and job list
services to ensure that everything is handled by the scheduler as orchestrator. 
