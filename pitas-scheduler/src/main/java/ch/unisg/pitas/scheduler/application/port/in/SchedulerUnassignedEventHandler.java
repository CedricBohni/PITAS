package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;

public interface SchedulerUnassignedEventHandler {

    void handleSchedulerUnassignedEvent(SchedulerUnassignedEvent schedulerUnassignedEvent) throws SchedulerNotFoundError;
}
