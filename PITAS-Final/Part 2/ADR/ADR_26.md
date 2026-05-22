# 26. ADR: Lazy initialization of Event Dispatcher

Date: 2024-11-30

## Status

Accepted

## Context

The auction house has an implemented event dispatcher to handle different events from the subscribed topics via MQTT.
The usage of this dispatcher in different classes introduces a cycle of some beans in the application context of the
auction house. Spring Boot create in the initialization process the different beans used in the application context. The
Spring IoC container needs to know from which point he has to create the beans. In a cycle it is not possible to find a
starting point and therefore the application can’t be built.

## Decision

We decided to load the beans for the started event not in the initializing process of the application. We made this
decision out of simplicity of the implementation. We are aware that it would be cleaner to change the architecture of
the auction house to prevent dependency cycles between different event listeners.

## Consequences

To implement this, we use the @Lazy initialization of a Bean in the event dispatcher. This annotation is provided by the
Spring Framework and ensures that the bean is created delayed. In contrast, when we configure a bean with lazy
initialization, it will only be created, and its dependencies will be injected once needed.

