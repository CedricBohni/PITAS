# 33. ADR: Direct Communication between external auction house and Worker Pool

Date: 2024-12-14

## Status

Accepted

## Context

The current implementation of the PITAS application limits communication exclusively to interactions between auction
houses. When an external auction house completes an auctioned job, we neither receive status updates nor have the
capability to request them. This constraint was established by the interoperability taskforce and is therefore
considered non-negotiable.

## Decision

We propose a shift in the communication model to enable direct interaction between the PITAS application’s worker pool
and the external auction house. This change would facilitate real-time status updates for ongoing jobs and streamline
communication by reducing the dependency on inter-auction house messaging. Under this approach, an auction house would
no longer send a resultCallback in the "auction won" event. Instead, it would provide the external auction house with
the ID of the assigned worker. This adjustment allows the external auction house to independently request output data
and track the status of the running job without relying on additional intermediary steps.

## Consequences

Despite the proposed benefits, the constraints set by the interoperability taskforce remain binding. These restrictions
prevent us from implementing the suggested changes. Consequently, the PITAS application must continue operating within
the existing communication framework, limiting its ability to support external auction house job tracking and updates.

