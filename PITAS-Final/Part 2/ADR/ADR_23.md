# 23. ADR: Standardization of Job Types Across Organizations

Date: 2024-11-23

## Status

Accepted

## Context

With the establishment of HTTP-based communication between auction houses, we have identified the need to standardize
job types across organizations. Currently, different organizations perform similar tasks but use varied job type names,
input requirements, and output formats. For example, multiple variations of a simple adder job exist, creating
redundancy and inefficiencies. Standardizing these job types would enable a more sophisticated and streamlined bidding
system, ensuring consistency and reducing complexity across organizational boundaries.
Despite its importance, the task force has neither addressed nor initiated efforts to create such a standard for job
types. This lack of coordination prevents immediate progress in this direction. While the benefits of standardization
are clear, achieving consensus among organizations will require collaboration and agreement on naming conventions, input
specifications, and expected outputs.

## Decision

We have decided to postpone the standardization of job types until broader discussions with other organizations can
occur and a unified approach can be agreed upon. However, in anticipation of future standardization, we will proactively
design our workers to allow for easier adaptation. This includes ensuring that new workers are implemented with
flexibility in mind, so they can be modified to align with any emerging standards with minimal effort.

## Consequences

By deferring the standardization effort, we avoid investing time and resources in an initiative that lacks immediate
feasibility due to the absence of task force guidance or organizational agreement. However, this decision underscores
the importance of remaining adaptable. Future modifications to align with a potential standard will likely require
adjustments to worker implementations, which we aim to minimize through forward-thinking design practices. Additionally,
without standardization, current inefficiencies in the bidding system persist, potentially reducing competitiveness and
operational effectiveness.
In conclusion, while job type standardization is essential for fostering a sophisticated bidding system, this initiative
will remain on hold until alignment with other organizations is achievable. Meanwhile, we will prepare for this
eventuality by embedding adaptability into the design of our workers, ensuring we can efficiently transition to a
unified standard when the opportunity arises.

