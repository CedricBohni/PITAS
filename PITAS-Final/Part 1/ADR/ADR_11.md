# 11. ADR - Code Sharing

Date: 2024-10-19

## Status

Accepted

## Context
Our project includes several distinct services which do not share common code.

## Decision
At this point of time under the current time resources at hand, we have decided not to employ a specific code sharing
pattern. We make this decision on the basis of our current architecture, where we have built an architecture that
consists of distinct services. Because the services are clearly distinguished in their responsibilities and
functionalities, there is no shared code. However, we acknowledge that this may become a relevant issue in the future,
at which point we will revisit the decision.

## Consequences
We currently do not use a code sharing pattern but may need to adapt this in the future as the application grows. 
