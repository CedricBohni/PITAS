# 6. ADR - Change Domain External Worker

# External Worker

Date: 2024-10-05

## Status
Accepted

## Context
The domain External Worker served the purpose to represent workers from an external Service. This will not be necessary
because the relationship to external workers is served in the Acution House.
We need a representation of an internal Worker to handle all available services in the Worker List.

## Decision
A new domain is created with the name "Worker". The worker domain is in a partnership relation with the scheduler.

## Consequences
A new service has to be created for the worker. This service depends on the scheduler list in an downstream
relationship. 