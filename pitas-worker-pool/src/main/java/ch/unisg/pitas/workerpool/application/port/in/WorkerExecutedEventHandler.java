package ch.unisg.pitas.workerpool.application.port.in;


import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;

public interface WorkerExecutedEventHandler {

    void handleWorkerExecuted(WorkerExecutedEvent workerFinishedJobEvent) throws WorkerNotFoundError;
}
