package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;

public interface WorkerStartedEventHandler {

    void handleWorkerStarted(WorkerStartedEvent workerStartedEvent) throws SchedulerNotFoundError;
}
