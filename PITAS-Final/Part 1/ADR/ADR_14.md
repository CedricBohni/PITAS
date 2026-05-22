# 14. ADR - Circuit Breaker

Date: 2024-10-19

## Status

Accepted

## Context
We conducted several latency tests with Chaos Monkey and came to the realization that we have the danger of letting the
end user go into an infinite loop.

## Decision
We have decided to include an additional circuit breaker for the potentially affected end user endpoints. More
specifically, we focus on the worker-pool first by including an additional circuit breaker in the app-service, modeled
after the circuit breaker for the jobs service. We focus on the worker-pool at this point of time because we lack the
resources and time to implement a specific circuit breaker for each of the services, however we may include them at a
future point in time.

## Consequences
We implement a new circuit breaker in the apps service, which proceeds the worker-pool service. Requests are now not
arriving directly at the worker-pool service but go to the circuit breaker first, which forwards the request to the
worker-pool service. If the request is not returned within 1 sec from the worker-pool, the circuit breaker returns an
internal server error to the end user. This prevents the end user going into an infinite loop when sending requests to
the worker-pool service. We may want to include additional circuit breakers for each service in the future to let all
request go through a circuit breaker, however this is currently not feasible out of time restraints.
