package ch.unisg.pitas.scheduler.application.port.in;

import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;

public interface WorkerExecutedEventHandler {

    void handleWorkerExecuted(WorkerExecutedEvent workerExecutedEvent) throws SchedulerNotFoundError;
}
